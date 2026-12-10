/*
 * Bản đồ điểm du lịch (trang Du lịch và trang chi tiết) – Leaflet + OpenStreetMap.
 * Điểm đọc từ danh sách #sites-points (data-lat, data-lng, data-name, data-category, data-url).
 */
(function () {
    var el = document.getElementById('sites-map');
    if (!el || typeof L === 'undefined') { return; }
    var map = L.map(el, { scrollWheelZoom: false });
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);

    fetch(el.dataset.province).then(function (r) { return r.json(); }).then(function (geo) {
        L.geoJSON(geo, { interactive: false,
            style: { color: '#b91c1c', weight: 2, fillColor: '#ef4444', fillOpacity: 0.05 } }).addTo(map);
    }).catch(function () {});

    var latlngs = [];
    document.querySelectorAll('#sites-points li').forEach(function (li) {
        var ll = [parseFloat(li.dataset.lat), parseFloat(li.dataset.lng)];
        if (isNaN(ll[0]) || isNaN(ll[1])) { return; }
        latlngs.push(ll);
        var box = document.createElement('div');
        var b = document.createElement('strong'); b.textContent = li.dataset.name; box.appendChild(b);
        if (li.dataset.category) {
            box.appendChild(document.createElement('br'));
            box.appendChild(document.createTextNode(li.dataset.category));
        }
        if (li.dataset.url) {
            box.appendChild(document.createElement('br'));
            var a = document.createElement('a'); a.href = li.dataset.url; a.textContent = 'Xem chi tiết →'; box.appendChild(a);
        }
        L.marker(ll, { title: li.dataset.name }).addTo(map).bindPopup(box);
    });

    if (latlngs.length === 1) {
        map.setView(latlngs[0], parseInt(el.dataset.zoom || '13', 10));
    } else if (latlngs.length > 1) {
        map.fitBounds(latlngs, { padding: [30, 30] });
    } else {
        map.fitBounds([[20.68, 106.12], [21.24, 106.62]]);
    }
})();
