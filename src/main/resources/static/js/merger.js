// Lọc bảng đối chiếu sáp nhập ngay trên trang (không phân biệt dấu).
(function () {
    var input = document.getElementById('merger-filter');
    var count = document.getElementById('merger-count');
    if (!input) return;
    var rows = Array.prototype.slice.call(document.querySelectorAll('.merger-table tbody tr'));

    function normalize(s) {
        return s.normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D')
            .toLowerCase().replace(/\s+/g, ' ').trim();
    }

    function apply() {
        var q = normalize(input.value);
        var shown = 0;
        rows.forEach(function (tr) {
            var ok = !q || tr.getAttribute('data-search').indexOf(q) !== -1;
            tr.hidden = !ok;
            if (ok) shown++;
        });
        count.textContent = q ? ('Có ' + shown + ' đơn vị mới khớp với "' + input.value + '".') : '';
    }

    input.addEventListener('input', apply);
    // Mở trang với #dv-<mã>: tô sáng dòng đó.
    if (location.hash.indexOf('#dv-') === 0) {
        var tr = document.getElementById(location.hash.slice(1));
        if (tr) tr.classList.add('highlight');
    }
})();
