/*
 * Nhạc nền cho website.
 * - Tự phát nếu trình duyệt cho phép; nếu bị chặn thì phát ở lần bấm/chạm/gõ phím đầu tiên.
 * - Ghi nhớ vị trí đang nghe khi chuyển trang (sessionStorage) để phát tiếp, không phát lại từ đầu.
 * - Ghi nhớ lựa chọn tắt nhạc của người dùng (localStorage).
 * - Tự tạm dừng khi video bài hát trên trang bắt đầu phát (sự kiện 'hd-pause-music').
 */
(function () {
    var audio = document.getElementById('music-audio');
    var player = document.getElementById('music-player');
    var button = document.getElementById('music-toggle');
    var status = document.getElementById('music-status');
    if (!audio || !player || !button) return;

    var KEY_OFF = 'hd-music-off';     // người dùng đã tắt nhạc
    var KEY_TIME = 'hd-music-time';   // vị trí đang nghe

    audio.volume = 0.5;
    var videoPlaying = false;         // đang xem video bài hát → không tự bật nhạc nền

    function render(playing) {
        player.classList.toggle('playing', playing);
        status.textContent = playing ? 'Đang phát' : 'Bấm để nghe nhạc';
        button.setAttribute('aria-pressed', playing ? 'true' : 'false');
    }

    function play() {
        var p = audio.play();
        if (p && p.catch) {
            p.then(function () { render(true); }).catch(function () { render(false); waitForInteraction(); });
        }
    }

    // Trình duyệt chặn tự phát → phát ở lần tương tác đầu tiên (trừ khi người dùng đã chủ động tắt)
    function waitForInteraction() {
        function start(e) {
            if (e && button.contains(e.target)) return; // nút bật/tắt tự xử lý
            remove();
            if (localStorage.getItem(KEY_OFF) !== '1' && !videoPlaying) play();
        }
        function remove() {
            ['pointerdown', 'keydown', 'touchstart'].forEach(function (t) {
                document.removeEventListener(t, start, true);
            });
        }
        ['pointerdown', 'keydown', 'touchstart'].forEach(function (t) {
            document.addEventListener(t, start, true);
        });
    }

    button.addEventListener('click', function () {
        if (audio.paused) {
            localStorage.removeItem(KEY_OFF);
            play();
        } else {
            audio.pause();
            localStorage.setItem(KEY_OFF, '1');
            render(false);
        }
    });

    // Phát tiếp từ vị trí cũ khi chuyển trang
    var saved = parseFloat(sessionStorage.getItem(KEY_TIME));
    if (!isNaN(saved)) {
        audio.addEventListener('loadedmetadata', function () {
            if (saved < audio.duration) audio.currentTime = saved;
        }, { once: true });
    }
    function saveTime() {
        if (!audio.paused) sessionStorage.setItem(KEY_TIME, String(audio.currentTime));
    }
    window.addEventListener('pagehide', saveTime);
    setInterval(saveTime, 2000);

    audio.addEventListener('error', function () { player.hidden = true; });

    // Video bài hát bắt đầu phát → tạm dừng nhạc nền (không ghi nhớ là "đã tắt")
    window.addEventListener('hd-pause-music', function () {
        videoPlaying = true;
        if (!audio.paused) {
            audio.pause();
            render(false);
        }
    });

    render(false);
    if (localStorage.getItem(KEY_OFF) !== '1') {
        play();
    }
})();
