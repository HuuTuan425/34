/*
 * Bản đồ một huyện (trang chi tiết huyện) – Leaflet + nền OpenStreetMap.
 * Dùng cả cho trang xã (data-zoom: phóng to quanh ghim vị trí xã).
 * Viền đậm: ranh giới huyện (/data/huyen/{slug}.geojson); viền mờ: ranh giới tỉnh.
 * Dữ liệu ranh giới © OpenStreetMap contributors (ODbL).
 */
(function () {
    var el = document.getElementById('district-map');
    if (!el || typeof L === 'undefined') {
        return;
    }

    var map = L.map(el, { scrollWheelZoom: false })
        .fitBounds(L.latLngBounds([20.68, 106.12], [21.24, 106.62]));

    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);

    function load(url) {
        return fetch(url).then(function (r) {
            if (!r.ok) { throw new Error(r.status); }
            return r.json();
        });
    }

    // Ranh giới tỉnh (mờ, để thấy vị trí huyện trong tỉnh)
    load(el.dataset.province).then(function (geo) {
        L.geoJSON(geo, {
            interactive: false,
            style: { color: '#7f1d1d', weight: 1.5, dashArray: '6 4', fill: false, opacity: 0.6 }
        }).addTo(map);
    }).catch(function () {});

    // Ranh giới huyện
    load(el.dataset.geojson).then(function (geo) {
        var layer = L.geoJSON(geo, {
            style: { color: '#b91c1c', weight: 3, fillColor: '#ef4444', fillOpacity: 0.12 }
        }).addTo(map);
        layer.bindTooltip(el.dataset.name, { sticky: true });
        var zoom = parseInt(el.dataset.zoom, 10), plat = parseFloat(el.dataset.lat), plng = parseFloat(el.dataset.lng);
        if (!isNaN(zoom) && !isNaN(plat) && !isNaN(plng)) {
            // Trang xã: phóng to quanh vị trí xã
            map.setView([plat, plng], zoom);
        } else {
            map.fitBounds(layer.getBounds(), { padding: [16, 16] });
        }
    }).catch(function () {});

    // Điểm trung tâm hành chính
    var lat = parseFloat(el.dataset.lat), lng = parseFloat(el.dataset.lng);
    if (!isNaN(lat) && !isNaN(lng)) {
        var box = document.createElement('div');
        var b = document.createElement('strong');
        b.textContent = el.dataset.name;
        box.appendChild(b);
        if (el.dataset.center) {
            box.appendChild(document.createElement('br'));
            box.appendChild(document.createTextNode('Trung tâm: ' + el.dataset.center));
        }
        L.marker([lat, lng], { title: el.dataset.center || el.dataset.name })
            .addTo(map).bindPopup(box);
    }
})();
