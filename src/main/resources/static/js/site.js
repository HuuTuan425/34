/* Nút "lên đầu trang": hiện khi đã cuộn xuống quá 1 màn hình. */
(function () {
    var btn = document.getElementById('to-top');
    if (!btn) { return; }
    function update() { btn.hidden = window.scrollY < window.innerHeight; }
    window.addEventListener('scroll', update, { passive: true });
    update();
    btn.addEventListener('click', function () {
        var reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        window.scrollTo({ top: 0, behavior: reduce ? 'auto' : 'smooth' });
    });
})();
