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

/* Kính lúp trên thanh menu: mở/đóng ô tìm kiếm thả xuống (không có JS thì là link tới trang Tìm kiếm). */
(function () {
    var btn = document.querySelector('.search-toggle');
    var pop = document.getElementById('search-pop');
    if (!btn || !pop) { return; }
    function close() { pop.hidden = true; btn.setAttribute('aria-expanded', 'false'); }
    btn.addEventListener('click', function (e) {
        e.preventDefault();
        var open = pop.hidden;
        pop.hidden = !open;
        btn.setAttribute('aria-expanded', String(open));
        if (open) { pop.querySelector('input').focus(); }
    });
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape' && !pop.hidden) { close(); btn.focus(); } });
    document.addEventListener('click', function (e) {
        if (!pop.hidden && !pop.contains(e.target) && !btn.contains(e.target)) { close(); }
    });
})();
