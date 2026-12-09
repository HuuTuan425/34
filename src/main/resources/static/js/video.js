/*
 * Nhúng video bài hát từ YouTube (chế độ youtube-nocookie, tăng quyền riêng tư).
 * Khi video bắt đầu phát → phát sự kiện 'hd-pause-music' để nhạc nền tạm dừng, tránh phát chồng.
 */
(function () {
    var el = document.getElementById('yt-player');
    if (!el) return;
    var videoId = el.getAttribute('data-video-id');
    var title = el.getAttribute('data-title') || 'Video bài hát';

    window.onYouTubeIframeAPIReady = function () {
        new YT.Player('yt-player', {
            host: 'https://www.youtube-nocookie.com',
            videoId: videoId,
            playerVars: { rel: 0, modestbranding: 1, playsinline: 1 },
            events: {
                onReady: function (e) {
                    var iframe = e.target.getIframe();
                    iframe.setAttribute('title', title);
                },
                onStateChange: function (e) {
                    if (e.data === YT.PlayerState.PLAYING) {
                        window.dispatchEvent(new Event('hd-pause-music'));
                    }
                }
            }
        });
    };

    var tag = document.createElement('script');
    tag.src = 'https://www.youtube.com/iframe_api';
    tag.onerror = function () {
        // Không tải được trình phát của YouTube → hiển thị link xem trực tiếp
        el.innerHTML = '<p><a href="https://www.youtube.com/watch?v=' + encodeURIComponent(videoId) +
            '" target="_blank" rel="noopener">Xem video trên YouTube</a></p>';
    };
    document.head.appendChild(tag);
})();
