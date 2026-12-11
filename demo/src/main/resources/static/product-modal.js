/* Modal de detalle de producto — compartido por inicio, productos y tienda.
   Abre la ficha completa (imagen, descripcion, SKU, marca, stock, precio
   con oferta y boton de compra/carrito) sin salir de la pagina. */

(function () {
  const currency = new Intl.NumberFormat('es-PE', {
    style: 'currency',
    currency: 'PEN'
  });

  /* Inyecta el DOM del modal una sola vez */
  const modal = document.createElement('div');
  modal.className = 'product-modal';
  modal.id = 'productModal';
  modal.innerHTML = `
    <div class="product-modal-backdrop" data-close="1"></div>
    <div class="product-modal-card" role="dialog" aria-modal="true" aria-label="Detalle del producto">
      <button class="product-modal-close" aria-label="Cerrar" data-close="1">&times;</button>
      <div class="product-modal-grid">
        <div class="pm-media">
          <img class="product-modal-img" id="pmImg" alt="">
          <div class="pm-thumbs" id="pmThumbs"></div>
        </div>
        <div class="product-modal-info">
          <span class="badge" id="pmCat"></span>
          <h3 id="pmName"></h3>
          <p id="pmDesc"></p>
          <ul class="product-modal-specs" id="pmSpecs"></ul>
          <div id="pmOffer"></div>
          <div class="product-modal-price" id="pmPrice"></div>
          <button class="primary-btn" id="pmBtn"></button>
          <div class="pm-pagos">
            <span class="pm-pagos-titulo">Pago seguro con MercadoPago</span>
            <div class="pm-pagos-chips">
              <span class="chip-pago chip-visa">VISA</span>
              <span class="chip-pago chip-mc" title="Mastercard"><i></i><i></i></span>
              <span class="chip-pago chip-diners">Diners</span>
              <span class="chip-pago chip-yape">Yape</span>
              <span class="chip-pago chip-plin">Plin</span>
              <span class="chip-pago chip-mp">MP</span>
            </div>
            <span class="pm-cuotas" id="pmCuotas"></span>
          </div>
        </div>
      </div>
    </div>
  `;
  document.body.appendChild(modal);

  modal.addEventListener('click', (event) => {
    if (event.target.dataset.close) cerrarDetalleProducto();
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') cerrarDetalleProducto();
  });

  function cerrarDetalleProducto() {
    modal.classList.remove('open');
  }

  /* "imagenes" viene como JSON array; tolera formatos legados */
  function parseGaleria(valor) {
    if (!valor) return [];
    if (Array.isArray(valor)) return valor;
    try {
      const parsed = JSON.parse(valor);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return String(valor).split(/[\n,]+/).map((u) => u.trim()).filter(Boolean);
    }
  }

  async function abrirDetalleProducto(idProducto) {
    const img = document.getElementById('pmImg');
    const name = document.getElementById('pmName');
    const desc = document.getElementById('pmDesc');
    const specs = document.getElementById('pmSpecs');
    const offer = document.getElementById('pmOffer');
    const price = document.getElementById('pmPrice');
    const cat = document.getElementById('pmCat');
    const btn = document.getElementById('pmBtn');
    const cuotas = document.getElementById('pmCuotas');
    const thumbs = document.getElementById('pmThumbs');

    /* Estado de carga inmediato */
    cat.textContent = 'Cargando...';
    name.textContent = 'Cargando producto...';
    desc.textContent = '';
    specs.innerHTML = '';
    offer.innerHTML = '';
    price.innerHTML = '';
    if (cuotas) cuotas.textContent = '';
    if (thumbs) thumbs.innerHTML = '';
    btn.textContent = '...';
    btn.disabled = true;
    modal.classList.add('open');

    try {
      const response = await fetch(`/api/tienda/productos/${idProducto}`);
      if (!response.ok) throw new Error(`Error ${response.status}`);
      const product = await response.json();

      img.src = product.imagen || 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80';
      img.alt = product.nombre || 'Producto';

      /* Galeria: imagen principal + miniaturas clickeables */
      const principal = product.imagen || '';
      const galeria = [principal, ...parseGaleria(product.imagenes)].filter(Boolean)
        .filter((url, i, arr) => arr.indexOf(url) === i);
      if (thumbs) {
        thumbs.innerHTML = '';
        if (galeria.length > 1) {
          galeria.forEach((url, i) => {
            const t = document.createElement('button');
            t.type = 'button';
            t.className = 'pm-thumb' + (i === 0 ? ' activa' : '');
            t.setAttribute('aria-label', `Ver imagen ${i + 1}`);
            const mini = document.createElement('img');
            mini.src = url;
            mini.alt = '';
            mini.loading = 'lazy';
            t.appendChild(mini);
            t.addEventListener('click', () => {
              img.src = url;
              thumbs.querySelectorAll('.pm-thumb').forEach((el) => el.classList.remove('activa'));
              t.classList.add('activa');
            });
            thumbs.appendChild(t);
          });
        }
      }
      cat.textContent = product.categoria || 'Catálogo';
      name.textContent = product.nombre || '';
      desc.textContent = product.descripcion || 'Producto disponible para compra online.';
      specs.innerHTML = `
        <li><strong>SKU:</strong> ${product.codigoSku || '-'}</li>
        <li><strong>Marca:</strong> ${product.marca || '-'}</li>
        <li><strong>Stock:</strong> ${product.stock ?? '-'} unidades</li>
        <li><strong>Categoria:</strong> ${product.categoria || '-'}</li>
      `;

      if (product.enPromocion) {
        offer.innerHTML = `<p class="offer-banner">🔥 ${product.mensajeOferta || 'Oferta especial'}</p>`;
        price.innerHTML = `
          <span class="price-old">${currency.format(product.precioOriginal || 0)}</span>
          <span class="price price-new">${currency.format(product.precio || 0)}</span>
          <span class="pm-percent">-${Number(product.descuento)}%</span>
        `;
      } else {
        offer.innerHTML = '';
        price.innerHTML = `<span class="price">${currency.format(product.precio || 0)}</span>`;
      }

      /* Cuotas: 6 pagos sobre el precio final (igual que la tienda) */
      if (cuotas) {
        cuotas.textContent = `Págalo en 6 cuotas desde ${currency.format((Number(product.precio) || 0) / 6)}`;
      }

      btn.disabled = false;
      if (typeof window.addToCart === 'function') {
        btn.textContent = 'Agregar al carrito';
        btn.className = 'primary-btn' + (product.enPromocion ? ' offer-btn' : '');
        btn.onclick = () => {
          window.addToCart(product.idProducto);
          cerrarDetalleProducto();
        };
      } else {
        btn.textContent = 'Comprar ahora';
        btn.className = 'primary-btn' + (product.enPromocion ? ' offer-btn' : '');
        btn.onclick = () => {
          window.comprarAhora(product.idProducto, product.categoria || '');
        };
      }
    } catch (error) {
      cerrarDetalleProducto();
      console.error('Error cargando detalle del producto:', error);
      if (typeof window.toast === 'function') {
        window.toast('No se pudo cargar el producto');
      }
    }
  }

  window.abrirDetalleProducto = abrirDetalleProducto;
  window.cerrarDetalleProducto = cerrarDetalleProducto;
})();
