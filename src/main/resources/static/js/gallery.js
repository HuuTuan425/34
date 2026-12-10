// Xem ảnh lớn trong thư viện ảnh (phím ← → để chuyển, Esc để đóng).
(function () {
    var dialog = document.getElementById('lightbox');
    if (!dialog || typeof dialog.showModal !== 'function') return;
    var items = Array.prototype.slice.call(document.querySelectorAll('.gallery-item'));
    var img = document.getElementById('lightbox-img');
    var title = document.getElementById('lightbox-title');
    var credit = document.getElementById('lightbox-credit');
    var current = 0;

    function show(i) {
        current = (i + items.length) % items.length;
        var fig = items[current];
        var thumb = fig.querySelector('img');
        var link = fig.querySelector('figcaption a');
        var small = fig.querySelector('figcaption small');
        img.src = thumb.src;
        img.alt = thumb.alt;
        title.textContent = link.textContent;
        title.href = link.href;
        credit.textContent = small ? small.textContent : '';
    }

    items.forEach(function (fig, i) {
        fig.querySelector('.gallery-open').addEventListener('click', function () {
            show(i);
            dialog.showModal();
        });
    });
    dialog.querySelector('.lightbox-close').addEventListener('click', function () { dialog.close(); });
    dialog.querySelector('.prev').addEventListener('click', function () { show(current - 1); });
    dialog.querySelector('.next').addEventListener('click', function () { show(current + 1); });
    dialog.addEventListener('click', function (e) { if (e.target === dialog) dialog.close(); });
    dialog.addEventListener('keydown', function (e) {
        if (e.key === 'ArrowLeft') show(current - 1);
        if (e.key === 'ArrowRight') show(current + 1);
    });
})();
