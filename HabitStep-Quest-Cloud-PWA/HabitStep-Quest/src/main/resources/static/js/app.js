// 1. テーマ＆サウンド設定初期化
(function initPrefs() {
    if (localStorage.getItem('habitstep-theme') === 'dark') {
        document.documentElement.setAttribute('data-theme', 'dark');
    }
})();

function toggleTheme() {
    const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
    if (isDark) {
        document.documentElement.removeAttribute('data-theme');
        localStorage.setItem('habitstep-theme', 'light');
    } else {
        document.documentElement.setAttribute('data-theme', 'dark');
        localStorage.setItem('habitstep-theme', 'dark');
    }
}

function isSoundEnabled() {
    return localStorage.getItem('habitstep-sound') !== 'off';
}

function toggleSound() {
    const next = isSoundEnabled() ? 'off' : 'on';
    localStorage.setItem('habitstep-sound', next);
    updateSoundLabel();
    if (next === 'on') playSound('coin');
}

function updateSoundLabel() {
    const el = document.getElementById('soundToggleLabel');
    if (el) {
        el.textContent = isSoundEnabled() ? '🔊 効果音: ON' : '🔇 効果音: OFF';
    }
}

// 2. Web Audio API によるレトロRPG効果音合成（外部ファイル不要！）
function playSound(type) {
    if (!isSoundEnabled()) return;
    try {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (!AudioCtx) return;
        const ctx = new AudioCtx();

        function beep(freq, startTime, duration, waveType = 'square', vol = 0.08) {
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.type = waveType;
            osc.frequency.setValueAtTime(freq, ctx.currentTime + startTime);
            gain.gain.setValueAtTime(vol, ctx.currentTime + startTime);
            gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + startTime + duration);
            osc.connect(gain);
            gain.connect(ctx.destination);
            osc.start(ctx.currentTime + startTime);
            osc.stop(ctx.currentTime + startTime + duration);
        }

        if (type === 'coin') {
            // コイン獲得音（B5 -> E6）
            beep(987.77, 0.00, 0.09, 'square', 0.07);
            beep(1318.51, 0.08, 0.22, 'square', 0.07);
        } else if (type === 'levelup') {
            // RPG レベルアップファンファーレ！
            const notes = [523.25, 523.25, 523.25, 523.25, 415.30, 466.16, 523.25, 466.16, 523.25];
            const times = [0.00, 0.13, 0.26, 0.39, 0.54, 0.72, 0.90, 1.05, 1.18];
            const durs  = [0.10, 0.10, 0.10, 0.13, 0.15, 0.15, 0.12, 0.10, 0.45];
            notes.forEach((n, i) => beep(n, times[i], durs[i], 'triangle', 0.12));
        } else if (type === 'boss') {
            // ボス討伐ファンファーレ！
            const notes = [392.00, 523.25, 659.25, 783.99, 659.25, 1046.50];
            const times = [0.00, 0.10, 0.20, 0.30, 0.44, 0.56];
            const durs  = [0.09, 0.09, 0.09, 0.12, 0.10, 0.50];
            notes.forEach((n, i) => beep(n, times[i], durs[i], 'sawtooth', 0.08));
        } else if (type === 'roulette') {
            beep(660, 0.00, 0.04, 'sine', 0.06);
        }
    } catch (e) {
        // ブラウザ自動再生ポリシー時は無視
    }
}

// 3. パートナーキャラクターのリアクション（クリックでランダム会話）
const partnerQuotes = [
    "🔥 今日も一歩ずつ進めば、昨日の自分を超えられるぞ！",
    "💡 迷ったら『運命のルーレット』で最初の1タスクを決めよう！",
    "⏱️ 集中できない時は『▶ 集中』ボタンで25分タイマーを試してみて！",
    "🏆 継続は最強の魔法だ！30日達成で伝説のフェニックスに進化するぞ！",
    "✨ 小さな習慣の積み重ねが、やがて大きなボス（長期目標）を倒す力になる！",
    "🎮 隠しコマンド『↑↑↓↓←→←→BA』を知っているか…？"
];

function petPartner() {
    playSound('coin');
    const speechEl = document.getElementById('partnerSpeechText');
    const boxEl = document.getElementById('partnerAvatarBox');
    if (speechEl) {
        const msg = partnerQuotes[Math.floor(Math.random() * partnerQuotes.length)];
        speechEl.textContent = msg;
    }
    if (boxEl) {
        boxEl.style.transform = 'scale(1.18) rotate(8deg)';
        setTimeout(() => { boxEl.style.transform = ''; }, 220);
    }
}

// 4. 運命のルーレット（未完了タスクからランダム選出）
let rouletteTimer = null;
let chosenRouletteTask = "";

function openRouletteModal() {
    const candidates = [];
    document.querySelectorAll('.task-row:not(.is-done) .task-name').forEach(el => {
        candidates.push(el.textContent.trim());
    });

    const modal = document.getElementById('rouletteModal');
    const slot = document.getElementById('rouletteSlot');
    const startBtn = document.getElementById('rouletteFocusBtn');
    if (!modal || !slot) return;

    modal.classList.add('open');
    startBtn.style.display = 'none';

    if (candidates.length === 0) {
        slot.textContent = "🎉 未完了タスクはゼロ！すべて達成済みです！";
        return;
    }

    let count = 0;
    clearInterval(rouletteTimer);
    rouletteTimer = setInterval(() => {
        const pick = candidates[Math.floor(Math.random() * candidates.length)];
        slot.textContent = "🎰 " + pick;
        playSound('roulette');
        count++;
        if (count > 18) {
            clearInterval(rouletteTimer);
            chosenRouletteTask = pick;
            slot.textContent = "🎯 運命の指令：「" + pick + "」";
            playSound('coin');
            startBtn.style.display = 'inline-flex';
        }
    }, 75);
}

function closeRouletteModal() {
    clearInterval(rouletteTimer);
    const modal = document.getElementById('rouletteModal');
    if (modal) modal.classList.remove('open');
}

function startRouletteFocus() {
    closeRouletteModal();
    if (chosenRouletteTask) {
        startFocusSession(chosenRouletteTask);
    }
}

// 5. 実績トロフィー図鑑モーダル
function openTrophyModal() {
    const modal = document.getElementById('trophyModal');
    if (modal) {
        playSound('coin');
        modal.classList.add('open');
    }
}

function closeTrophyModal() {
    const modal = document.getElementById('trophyModal');
    if (modal) modal.classList.remove('open');
}

// 6. パスワード表示切替
function togglePasswordField(inputId, btn) {
    const input = document.getElementById(inputId);
    if (!input) return;
    if (input.type === 'password') {
        input.type = 'text';
        if (btn) btn.textContent = '隠す';
    } else {
        input.type = 'password';
        if (btn) btn.textContent = '表示';
    }
}

// 7. カスタム確認モーダル
let pendingFormToSubmit = null;

function openConfirmModal(title, message, confirmBtnText, isDanger, formElement) {
    pendingFormToSubmit = formElement;
    document.getElementById('modalTitle').textContent = title;
    document.getElementById('modalMessage').textContent = message;
    const confirmBtn = document.getElementById('modalConfirmBtn');
    confirmBtn.textContent = confirmBtnText || '確定する';
    confirmBtn.className = isDanger ? 'btn btn-danger' : 'btn btn-primary';
    document.getElementById('confirmModal').classList.add('open');
}

function closeConfirmModal() {
    document.getElementById('confirmModal').classList.remove('open');
    pendingFormToSubmit = null;
}

// 8. コマンドパレット (Ctrl+K) & 隠しコナミコマンド
function openCommandPalette() {
    const el = document.getElementById('cmdPalette');
    if (!el) return;
    el.classList.add('open');
    const input = document.getElementById('cmdInput');
    if (input) {
        input.value = '';
        filterCommands('');
        setTimeout(() => input.focus(), 50);
    }
}

function closeCommandPalette() {
    const el = document.getElementById('cmdPalette');
    if (el) el.classList.remove('open');
}

function filterCommands(q) {
    const kw = q.trim().toLowerCase();
    document.querySelectorAll('.cmd-item').forEach(item => {
        item.style.display = item.textContent.toLowerCase().includes(kw) ? 'flex' : 'none';
    });
}

const konamiSeq = ['ArrowUp','ArrowUp','ArrowDown','ArrowDown','ArrowLeft','ArrowRight','ArrowLeft','ArrowRight','b','a'];
let konamiPos = 0;

document.addEventListener('keydown', (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault();
        openCommandPalette();
        return;
    }
    if (e.key === 'Escape') {
        closeConfirmModal();
        closeCommandPalette();
        closeRouletteModal();
        closeTrophyModal();
        return;
    }
    // コナミコマンド判定
    const expected = konamiSeq[konamiPos];
    if (e.key === expected || e.key.toLowerCase() === expected) {
        konamiPos++;
        if (konamiPos === konamiSeq.length) {
            konamiPos = 0;
            playSound('levelup');
            launchConfetti();
            const speechEl = document.getElementById('partnerSpeechText');
            if (speechEl) speechEl.textContent = "🌈 伝説の隠しコマンド発動！勇者のモチベーションが限界突破した！！";
        }
    } else {
        konamiPos = 0;
    }
});

// 9. リアルタイム検索＆フィルター
function filterTasks(keyword) {
    const q = keyword.trim().toLowerCase();
    document.querySelectorAll('.task-row').forEach(row => {
        const text = row.textContent.toLowerCase();
        row.style.display = text.includes(q) ? 'flex' : 'none';
    });
}

function filterHabitGroup(mode, btn) {
    btn.parentElement.querySelectorAll('.filter-pill').forEach(p => p.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('#habitTaskList .task-row').forEach(row => {
        const isDone = row.classList.contains('is-done');
        if (mode === 'all') row.style.display = 'flex';
        else if (mode === 'todo') row.style.display = !isDone ? 'flex' : 'none';
        else if (mode === 'done') row.style.display = isDone ? 'flex' : 'none';
    });
}

function filterLongGroup(mode, btn) {
    btn.parentElement.querySelectorAll('.filter-pill').forEach(p => p.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('#longTaskList .task-row').forEach(row => {
        const isUrgent = row.getAttribute('data-urgent') === 'true';
        if (mode === 'all') row.style.display = 'flex';
        else if (mode === 'urgent') row.style.display = isUrgent ? 'flex' : 'none';
    });
}

// 10. ポモドーロ集中タイマー
let focusSeconds = 25 * 60;
let focusInterval = null;
let focusRunning = false;

function startFocusSession(taskName) {
    const widget = document.getElementById('focusWidget');
    if (!widget) return;
    document.getElementById('focusTaskTitle').textContent = taskName;
    focusSeconds = 25 * 60;
    updateFocusDisplay();
    widget.classList.add('open');
    if (!focusRunning) toggleFocusTimer();
}

function toggleFocusTimer() {
    const btn = document.getElementById('focusToggleBtn');
    if (focusRunning) {
        clearInterval(focusInterval);
        focusRunning = false;
        btn.textContent = '▶ 再開';
    } else {
        focusRunning = true;
        btn.textContent = '⏸ 一時停止';
        focusInterval = setInterval(() => {
            if (focusSeconds > 0) {
                focusSeconds--;
                updateFocusDisplay();
            } else {
                clearInterval(focusInterval);
                focusRunning = false;
                btn.textContent = '▶ 再開';
                playSound('levelup');
                launchConfetti();
                alert('🎉 25分間の集中クエスト完了！ボーナス経験値を獲得しました！');
            }
        }, 1000);
    }
}

function closeFocusWidget() {
    clearInterval(focusInterval);
    focusRunning = false;
    const widget = document.getElementById('focusWidget');
    if (widget) widget.classList.remove('open');
}

function updateFocusDisplay() {
    const m = String(Math.floor(focusSeconds / 60)).padStart(2, '0');
    const s = String(focusSeconds % 60).padStart(2, '0');
    const disp = document.getElementById('focusTimerDisplay');
    if (disp) disp.textContent = `${m}:${s}`;
}

// 11. 紙吹雪（Confetti）演出
function launchConfetti() {
    const canvas = document.getElementById('confettiCanvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;

    const colors = ['#6366f1', '#ec4899', '#f59e0b', '#10b981', '#3b82f6', '#fde047'];
    const pieces = Array.from({ length: 150 }, () => ({
        x: Math.random() * canvas.width,
        y: Math.random() * canvas.height - canvas.height,
        w: Math.random() * 11 + 6,
        h: Math.random() * 6 + 4,
        color: colors[Math.floor(Math.random() * colors.length)],
        vy: Math.random() * 3.8 + 2.5,
        vx: (Math.random() - 0.5) * 3.5,
        rot: Math.random() * 360,
        vRot: (Math.random() - 0.5) * 9
    }));

    let frame = 0;
    function draw() {
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        pieces.forEach(p => {
            p.x += p.vx;
            p.y += p.vy;
            p.rot += p.vRot;
            ctx.save();
            ctx.translate(p.x, p.y);
            ctx.rotate((p.rot * Math.PI) / 180);
            ctx.fillStyle = p.color;
            ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
            ctx.restore();
        });
        frame++;
        if (frame < 200) {
            requestAnimationFrame(draw);
        } else {
            ctx.clearRect(0, 0, canvas.width, canvas.height);
        }
    }
    draw();
}

document.addEventListener('DOMContentLoaded', () => {
    updateSoundLabel();

    const confirmBtn = document.getElementById('modalConfirmBtn');
    if (confirmBtn) {
        confirmBtn.addEventListener('click', () => {
            if (pendingFormToSubmit) pendingFormToSubmit.submit();
        });
    }

    const toast = document.getElementById('appToast');
    if (toast) {
        setTimeout(() => {
            toast.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
            toast.style.opacity = '0';
            toast.style.transform = 'translateY(12px)';
            setTimeout(() => toast.remove(), 400);
        }, 5200);
    }

    if (document.body.getAttribute('data-celebrate') === 'true') {
        launchConfetti();
    }

    const se = document.body.getAttribute('data-sound');
    if (se) {
        playSound(se);
    }
});

// PWA Service Worker 登録
if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
        navigator.serviceWorker.register('/sw.js').catch(() => {});
    });
}
