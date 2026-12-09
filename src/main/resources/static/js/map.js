/*
 * Bản đồ tỉnh Hải Dương (trang Địa lý) – dùng Leaflet + nền OpenStreetMap.
 * Ranh giới tỉnh: /data/hai-duong.geojson (© OpenStreetMap contributors, ODbL).
 * Điểm huyện: đọc từ danh sách #hd-map-points (data-lat, data-lng).
 */
(function () {
    var el = document.getElementById('hd-map');
    if (!el || typeof L === 'undefined') {
        return;
    }

    var bounds = L.latLngBounds([20.68, 106.12], [21.24, 106.62]);
    var map = L.map(el, { scrollWheelZoom: false }).fitBounds(bounds);

    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);

    // Ranh giới tỉnh
    fetch(el.getAttribute('data-geojson'))
        .then(function (r) { return r.json(); })
        .then(function (geo) {
            var layer = L.geoJSON(geo, {
                style: { color: '#b91c1c', weight: 3, fillColor: '#ef4444', fillOpacity: 0.08 }
            }).addTo(map);
            map.fitBounds(layer.getBounds(), { padding: [10, 10] });
        })
        .catch(function () { /* không tải được ranh giới thì vẫn hiện bản đồ nền */ });

    // Điểm đánh dấu từng huyện
    var items = document.querySelectorAll('#hd-map-points li');
    items.forEach(function (li) {
        var link = li.querySelector('a');
        var marker = L.marker([parseFloat(li.dataset.lat), parseFloat(li.dataset.lng)], {
            title: li.dataset.name
        }).addTo(map);

        var box = document.createElement('div');
        var name = document.createElement('strong');
        name.textContent = li.dataset.name;
        box.appendChild(name);
        if (li.dataset.center) {
            box.appendChild(document.createElement('br'));
            box.appendChild(document.createTextNode('Trung tâm: ' + li.dataset.center));
        }
        box.appendChild(document.createElement('br'));
        var more = document.createElement('a');
        more.href = link.href;
        more.textContent = 'Xem chi tiết →';
        box.appendChild(more);
        marker.bindPopup(box);

        // Rê chuột / bấm vào tên trong danh sách → mở điểm trên bản đồ
        li.addEventListener('mouseenter', function () { marker.openPopup(); });
        link.addEventListener('focus', function () { marker.openPopup(); });
    });
})();
