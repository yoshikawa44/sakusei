(async function () {
    const box = document.querySelector('.reminder');
    const on = document.getElementById('pushOn');
    const off = document.getElementById('pushOff');
    const test = document.getElementById('pushTest');
    const info = document.getElementById('pushInfo');
    let sub, reg, key;

    function show(text, active) {
        info.textContent = text;
        on.disabled = active || !key;
        off.disabled = !sub;
        test.disabled = !active;
    }

    async function request(action) {
        const data = sub.toJSON();
        const response = await fetch('/push/' + action, {
            method: 'POST',
            headers: {'Content-Type':'application/json', [box.dataset.header]:box.dataset.token},
            body: JSON.stringify({endpoint:data.endpoint, ...data.keys})
        });
        if (response.redirected) throw Error('もう一度ログインしてください。');
        if (response.status === 409) throw Error('別のアカウントで登録済みです。一度オフにしてから再登録してください。');
        if (!response.ok) throw Error('通知の処理に失敗しました。再読み込み後に再登録してください。');
        return (await response.json()).active;
    }

    if (!window.isSecureContext || !('serviceWorker' in navigator) ||
        !('PushManager' in window) || !('Notification' in window)) {
        info.textContent = 'HTTPSで開いてください。iPhoneはホーム画面に追加し、アイコンから起動してください。';
        return;
    }
    try {
        const response = await fetch('/push/key');
        key = (await response.json()).key;
        await navigator.serviceWorker.register('/sw.js');
        reg = await navigator.serviceWorker.ready;
        sub = await reg.pushManager.getSubscription();
        const active = sub && await request('status');
        show(!key ? 'サーバーに通知用の鍵が設定されていません。' :
            active ? '通知はオンです。' : '通知はオフです。', !!active);
    } catch (err) {
        info.textContent = '通知を準備できませんでした。再読み込みしてください。';
        return;
    }
    on.onclick = async () => {
        on.disabled = true;
        try {
            const permission = await Notification.requestPermission();
            if (permission !== 'granted') throw Error('端末の設定で通知を許可してください。');
            const raw = atob(key.replace(/-/g,'+').replace(/_/g,'/') + '=');
            const bytes = Uint8Array.from(raw, c => c.charCodeAt(0));
            sub = await reg.pushManager.subscribe({userVisibleOnly:true, applicationServerKey:bytes});
            await request('on');
            show('通知をオンにしました。テスト送信で確認できます。',true);
        } catch (err) { show(err.message,false); }
    };
    off.onclick = async () => {
        try {
            await request('off');
            await sub.unsubscribe();
            sub = null;
            show('通知をオフにしました。',false);
        } catch (err) { show(err.message,false); }
    };
    test.onclick = async () => {
        test.disabled = true;
        try {
            await request('test');
            show('送信を受け付けました。端末の通知を確認してください。',true);
        } catch (err) { show(err.message,false); }
    };
})();
