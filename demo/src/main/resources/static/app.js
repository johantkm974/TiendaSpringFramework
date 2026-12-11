const state = {
  productos: [],
  ventas: [],
  detalles: [],
  envios: [],
  usuarios: [],
  clientes: [],
  categorias: [],
  roles: [],
  banners: [],
  contenido: [],
  promociones: [],
  resumen: null,
  editingProductId: null,
  editingBannerId: null,
  editingContenidoId: null,
  editingPromoId: null,
  filtroZona: null
};

/* Mapa interactivo: zonas por pagina con etiquetas en lenguaje humano */
const MAPA_PAGINAS = [
  { id: "home", nombre: "Inicio" },
  { id: "nosotros", nombre: "Nosotros" },
  { id: "contactanos", nombre: "Contacto" },
  { id: "tienda", nombre: "Tienda" },
  { id: "productos", nombre: "Productos" },
  { id: "footer", nombre: "Pie de pagina" },
  { id: "login", nombre: "Login" }
];

const CLAVES_FOOTER = ["marca_texto", "correo", "telefono", "direccion", "facebook", "instagram", "tiktok"];

/*
 * Mapa de la pagina COMPLETA, en el mismo orden en que se ve en el sitio.
 * - sin "claves" y tipo "visual"  -> zona fija (sin textos editables)
 * - tipo "banner"                 -> bloque de banner (miniatura real)
 * - tipo "pie"                    -> pie de pagina (su contenido vive en la vista footer)
 * - con "claves"                  -> editable: al hacer clic filtra la tabla
 * - "ir"                          -> a que seccion del panel te lleva
 */
const MAPA_ZONAS = {
  home: [
    { id: "navbar", nombre: "Barra de navegacion", desc: "Logo, menu y enlaces de arriba", tipo: "visual", icono: "🧭" },
    { id: "banner", nombre: "Carrusel de banners", desc: "Imagenes o colores que rotan en la portada", tipo: "banner" },
    { id: "categorias", nombre: "Explorar categorias", desc: "Menu lateral de categorias", tipo: "visual", icono: "📂", ir: "categorias", donde: "Categorias" },
    { id: "ofertas", nombre: "Ofertas del dia", desc: "Franja de ofertas con descuentos", tipo: "visual", icono: "🔥", ir: "promociones", donde: "Promociones" },
    { id: "destacados", nombre: "Productos destacados", desc: "Cuadricula de destacados", tipo: "visual", icono: "⭐", ir: "productos", donde: "Productos" },
    { id: "razones", nombre: "Por que elegirnos", desc: "Titulo y subtitulo de la franja de confianza", icono: "✅", claves: ["seccion_razones_titulo", "seccion_razones_subtitulo"] },
    { id: "ayuda", nombre: "Necesitas ayuda?", desc: "Franja final de contacto rapido (texto fijo)", tipo: "visual", icono: "💬" },
    { id: "legado", nombre: "Textos guardados (hoy no se muestran)", desc: "Estan en la BD pero Inicio aun no los pinta", icono: "🕰️", claves: ["titulo_principal", "subtitulo_principal", "texto_boton_catalogo", "seccion_destacados_titulo", "seccion_destacados_subtitulo"] },
    { id: "pie", nombre: "Pie de pagina", desc: "Marca, contacto y redes (comun a todas las paginas)", tipo: "pie", icono: "📎" }
  ],
  nosotros: [
    { id: "navbar", nombre: "Barra de navegacion", desc: "Logo, menu y enlaces de arriba", tipo: "visual", icono: "🧭" },
    { id: "banner", nombre: "Banner de portada", desc: "Imagen de fondo con titulo y subtitulo", tipo: "banner", icono: "🖼️", claves: ["titulo", "subtitulo", "imagen_fondo"] },
    { id: "historia", nombre: "Nuestra historia", desc: "Titulo de la seccion", icono: "📖", claves: ["seccion_historia_titulo"] },
    { id: "mision", nombre: "Card Mision", desc: "Texto de la mision", icono: "🎯", claves: ["mision"] },
    { id: "vision", nombre: "Card Vision", desc: "Texto de la vision", icono: "🔭", claves: ["vision"] },
    { id: "valores", nombre: "Card Valores", desc: "Titulo y texto de valores", icono: "💎", claves: ["valores_titulo", "valores_texto"] },
    { id: "diferentes", nombre: "Por que somos diferentes", desc: "Franja verde con ventajas (texto fijo)", tipo: "visual", icono: "🏆" },
    { id: "equipo", nombre: "Nuestro equipo", desc: "Cards del equipo (texto fijo)", tipo: "visual", icono: "👥" },
    { id: "cta", nombre: "Quieres conocernos mas", desc: "Boton a contacto (texto fijo)", tipo: "visual", icono: "👉" },
    { id: "pie", nombre: "Pie de pagina", desc: "Marca, contacto y redes (comun a todas las paginas)", tipo: "pie", icono: "📎" }
  ],
  contactanos: [
    { id: "navbar", nombre: "Barra de navegacion", desc: "Logo, menu y enlaces de arriba", tipo: "visual", icono: "🧭" },
    { id: "banner", nombre: "Banner de portada", desc: "Imagen de fondo con titulo y subtitulo", tipo: "banner", icono: "🖼️", claves: ["titulo", "subtitulo", "imagen_fondo"] },
    { id: "datos", nombre: "Datos de contacto", desc: "Telefono, correo y direccion", icono: "📞", claves: ["telefono", "correo", "direccion"] },
    { id: "redes", nombre: "Redes sociales", desc: "Facebook, Instagram y TikTok", icono: "🌐", claves: ["facebook", "instagram", "tiktok"] },
    { id: "whatsapp", nombre: "Boton de WhatsApp", desc: "Numero y mensaje del boton flotante", icono: "💚", claves: ["whatsapp", "whatsapp_mensaje"] },
    { id: "formulario", nombre: "Formulario de contacto", desc: "Nombre, correo y mensaje (llegan a tu correo)", tipo: "visual", icono: "📝" },
    { id: "cta", nombre: "Prefieres comprar directamente", desc: "Franja verde con boton (texto fijo)", tipo: "visual", icono: "👉" },
    { id: "pie", nombre: "Pie de pagina", desc: "Marca, contacto y redes (comun a todas las paginas)", tipo: "pie", icono: "📎" }
  ],
  tienda: [
    { id: "navbar", nombre: "Barra de navegacion", desc: "Logo, menu y carrito", tipo: "visual", icono: "🧭" },
    { id: "banner", nombre: "Banner de tienda", desc: "Hero con imagen, titulo y boton", tipo: "banner" },
    { id: "portada", nombre: "Textos de la portada", desc: "Texto pequeno, titulo, subtitulo y boton", icono: "✏️", claves: ["eyebrow", "titulo_principal", "subtitulo_principal", "texto_boton"] },
    { id: "catalogo", nombre: "Catalogo", desc: "Filtros y cuadricula de productos", tipo: "visual", icono: "🗂️", ir: "productos", donde: "Productos" },
    { id: "carrito", nombre: "Panel del carrito", desc: "Lista de compra y total (automatico)", tipo: "visual", icono: "🛍️" },
    { id: "cuenta", nombre: "Ingreso / Mis compras", desc: "Modal del cliente (automatico)", tipo: "visual", icono: "👤" },
    { id: "pie", nombre: "Pie de pagina", desc: "Marca, contacto y redes (comun a todas las paginas)", tipo: "pie", icono: "📎" }
  ],
  productos: [
    { id: "navbar", nombre: "Barra de navegacion", desc: "Logo, menu y enlaces de arriba", tipo: "visual", icono: "🧭" },
    { id: "portada", nombre: "Cabecera de productos", desc: "Titulo, subtitulo y boton de compra", icono: "✏️", claves: ["titulo", "subtitulo", "texto_boton_comprar"] },
    { id: "grid", nombre: "Cuadricula de productos", desc: "Tarjetas con precio y boton (automatico)", tipo: "visual", icono: "🃏" },
    { id: "cta", nombre: "Listo para comprar", desc: "Franja oscura con boton (texto fijo)", tipo: "visual", icono: "👉" },
    { id: "pie", nombre: "Pie de pagina", desc: "Marca, contacto y redes (comun a todas las paginas)", tipo: "pie", icono: "📎" }
  ],
  login: [
    { id: "pantalla", nombre: "Pantalla de ingreso", desc: "Titulo, subtitulo y boton de acceso", icono: "🔑", claves: ["titulo", "subtitulo", "texto_boton"] },
    { id: "campos", nombre: "Campos de usuario y clave", desc: "Formulario de acceso (fijo)", tipo: "visual", icono: "📝" }
  ],
  footer: [
    { id: "marca", nombre: "Marca y descripcion", desc: "Logo SV y texto de la marca", icono: "🏷️", claves: ["marca_texto"] },
    { id: "navegacion", nombre: "Navegacion", desc: "Enlaces fijos: Inicio, Productos, Nosotros, Contacto", tipo: "visual", icono: "🔗" },
    { id: "servicio", nombre: "Servicio", desc: "Enlaces fijos: Tienda, Mis pedidos, Garantias", tipo: "visual", icono: "🛠️" },
    { id: "contacto", nombre: "Contacto", desc: "Telefono, correo y direccion", icono: "📇", claves: ["correo", "telefono", "direccion"] },
    { id: "redes", nombre: "Redes y libro de reclamaciones", desc: "Facebook, Instagram, TikTok e INDECOPI", icono: "📣", claves: ["facebook", "instagram", "tiktok"] }
  ]
};

const ETIQUETAS_CLAVE = {
  titulo: "Titulo",
  subtitulo: "Subtitulo",
  titulo_principal: "Titulo principal",
  subtitulo_principal: "Subtitulo principal",
  eyebrow: "Texto pequeno de arriba",
  texto_boton: "Texto del boton",
  texto_boton_catalogo: "Texto boton catalogo",
  texto_boton_comprar: "Texto boton comprar",
  imagen_fondo: "Imagen de fondo (banner)",
  seccion_razones_titulo: "Titulo - Razones",
  seccion_razones_subtitulo: "Subtitulo - Razones",
  seccion_destacados_titulo: "Titulo - Destacados",
  seccion_destacados_subtitulo: "Subtitulo - Destacados",
  seccion_historia_titulo: "Titulo - Nuestra historia",
  mision: "Mision",
  vision: "Vision",
  valores_titulo: "Titulo - Valores",
  valores_texto: "Texto - Valores",
  telefono: "Telefono",
  correo: "Correo",
  direccion: "Direccion",
  facebook: "Facebook",
  instagram: "Instagram",
  tiktok: "TikTok",
  whatsapp: "Numero de WhatsApp",
  whatsapp_mensaje: "Mensaje de WhatsApp",
  marca_texto: "Texto de la marca"
};

function etiquetaClave(clave) {
  return ETIQUETAS_CLAVE[clave] || clave;
}

function nombrePagina(id) {
  const p = MAPA_PAGINAS.find((x) => x.id === id);
  return p ? p.nombre : id;
}

let authToken = localStorage.getItem("authToken");

const currency = new Intl.NumberFormat("es-PE", {
  style: "currency",
  currency: "PEN"
});

const dateFormat = new Intl.DateTimeFormat("es-PE", {
  dateStyle: "medium",
  timeStyle: "short"
});

document.querySelectorAll(".nav-item").forEach((button) => {
  button.addEventListener("click", () => showView(button.dataset.view));
});

document.querySelectorAll("[data-go]").forEach((button) => {
  button.addEventListener("click", () => showView(button.dataset.go));
});

document.getElementById("refreshBtn").addEventListener("click", loadData);
document.getElementById("logoutBtn").addEventListener("click", logout);
document.getElementById("loginForm").addEventListener("submit", login);
document.getElementById("productSearch").addEventListener("input", renderProducts);
document.getElementById("productFilter").addEventListener("change", renderProducts);
document.getElementById("productForm").addEventListener("submit", saveProduct);
document.getElementById("cancelProductEditBtn").addEventListener("click", cancelProductEdit);

/* Formulario de Productos desplegable: oculto por defecto, aparece a la
   izquierda al pulsar "Nuevo producto" o "Editar" en la tarjeta. */
function syncProductGrid() {
  const form = document.getElementById("productForm");
  const grid = document.getElementById("productGrid");
  if (!form || !grid) return;
  const visible = !form.classList.contains("hidden");
  grid.classList.toggle("solo-tabla", !visible);
}

function abrirProductoForm() {
  const form = document.getElementById("productForm");
  form.classList.remove("hidden");
  syncProductGrid();
  form.scrollIntoView({ behavior: "smooth", block: "start" });
}

function cerrarProductoForm() {
  const form = document.getElementById("productForm");
  form.classList.add("hidden");
  syncProductGrid();
}

document.getElementById("nuevoProductoBtn").addEventListener("click", () => {
  resetProductForm();
  renderProducts();
  abrirProductoForm();
  const f = document.getElementById("productForm");
  if (f.nombre) f.nombre.focus();
});
document.getElementById("productCloseBtn").addEventListener("click", () => {
  cancelProductEdit();
  cerrarProductoForm();
  toast("Formulario cerrado");
});
syncProductGrid();

/* ── Formularios desplegables de las demas secciones (Ventas, Clientes,
   Envios, Usuarios, Categorias): ocultos por defecto; aparecen a la
   izquierda al pulsar "+ Nuevo ..." o "Editar" en la tabla. ── */
function syncFormGrid(formId, gridId) {
  const form = document.getElementById(formId);
  const grid = document.getElementById(gridId);
  if (!form || !grid) return;
  grid.classList.toggle("solo-tabla", form.classList.contains("hidden"));
}

function abrirForm(formId, gridId) {
  const form = document.getElementById(formId);
  if (!form) return;
  form.classList.remove("hidden");
  syncFormGrid(formId, gridId);
  form.scrollIntoView({ behavior: "smooth", block: "start" });
}

function cerrarForm(formId, gridId) {
  const form = document.getElementById(formId);
  if (!form) return;
  form.classList.add("hidden");
  syncFormGrid(formId, gridId);
}

const formulariosDesplegables = [
  { form: "saleForm",     grid: "saleGrid",     nuevo: "nuevaVentaBtn",     cerrar: "saleCloseBtn" },
  { form: "clientForm",   grid: "clientGrid",   nuevo: "nuevoClienteBtn",   cerrar: "clientCloseBtn" },
  { form: "shippingForm", grid: "shippingGrid", nuevo: "nuevoEnvioBtn",     cerrar: "shippingCloseBtn" },
  { form: "userForm",     grid: "userGrid",     nuevo: "nuevoUsuarioBtn",   cerrar: "userCloseBtn" },
  { form: "categoryForm", grid: "categoryGrid", nuevo: "nuevaCategoriaBtn", cerrar: "categoryCloseBtn" }
];

formulariosDesplegables.forEach((cfg) => {
  const nuevoBtn = document.getElementById(cfg.nuevo);
  const cerrarBtn = document.getElementById(cfg.cerrar);

  if (nuevoBtn) {
    nuevoBtn.addEventListener("click", () => {
      if (cfg.form === "categoryForm") {
        cancelCategoryEdit();
      } else {
        document.getElementById(cfg.form).reset();
      }
      abrirForm(cfg.form, cfg.grid);
      const primero = document.getElementById(cfg.form).querySelector("select, input:not([type=hidden]), textarea");
      if (primero) primero.focus();
    });
  }

  if (cerrarBtn) {
    cerrarBtn.addEventListener("click", () => {
      if (cfg.form === "categoryForm" && !document.getElementById("cancelCategoryEditBtn").classList.contains("hidden")) {
        cancelCategoryEdit();
      } else {
        document.getElementById(cfg.form).reset();
      }
      cerrarForm(cfg.form, cfg.grid);
      toast("Formulario cerrado");
    });
  }

  syncFormGrid(cfg.form, cfg.grid);
});

document.getElementById("categoryForm").addEventListener("submit", createCategory);
document.getElementById("cancelCategoryEditBtn").addEventListener("click", cancelCategoryEdit);
document.getElementById("categoryImageFile").addEventListener("change", function() {
  const preview = document.getElementById("categoryImagePreview");
  if (this.files && this.files[0]) {
    const reader = new FileReader();
    reader.onload = (e) => { preview.innerHTML = `<img src="${e.target.result}" style="max-height:80px;border-radius:6px">`; };
    reader.readAsDataURL(this.files[0]);
  } else {
    preview.innerHTML = "";
  }
});
document.getElementById("userForm").addEventListener("submit", createUser);
document.getElementById("clientForm").addEventListener("submit", createClient);
document.getElementById("saleForm").addEventListener("submit", createSale);
document.getElementById("shippingForm").addEventListener("submit", createShipping);
document.getElementById("bannerForm").addEventListener("submit", saveBanner);
document.getElementById("cancelBannerEditBtn").addEventListener("click", cancelBannerEdit);
document.getElementById("bannerImageFile").addEventListener("change", function() {
  const preview = document.getElementById("bannerImagePreview");
  const fileState = document.getElementById("bannerFileState");
  const nombre = this.files && this.files[0] ? this.files[0].name : "";
  if (fileState) {
    if (nombre) {
      const corta = nombre.length > 30 ? nombre.slice(0, 30) + "…" : nombre;
      fileState.textContent = corta;
      fileState.title = nombre;
      fileState.classList.add("con-archivo");
    } else {
      fileState.textContent = "Ningun archivo seleccionado";
      fileState.title = "Ningun archivo seleccionado";
      fileState.classList.remove("con-archivo");
    }
  }
  if (!preview) return;
  if (this.files && this.files[0]) {
    const reader = new FileReader();
    reader.onload = (e) => { preview.innerHTML = `<img src="${e.target.result}" alt="Previsualizacion del banner" style="max-height:80px;border-radius:6px">`; };
    reader.readAsDataURL(this.files[0]);
  } else {
    preview.innerHTML = "";
  }
});
document.getElementById("bannerForm").querySelector('input[name="imagenUrl"]').addEventListener("input", function() {
  const preview = document.getElementById("bannerImagePreview");
  if (!preview) return;
  const url = this.value.trim();
  preview.innerHTML = url ? `<img src="${url}" alt="Previsualizacion por URL" style="max-height:80px;border-radius:6px" onerror="this.parentElement.innerHTML=''">` : "";
});
document.getElementById("irBannersBtn").addEventListener("click", () => {
  showView("banners");
  renderBanners();
  toast("Seccion Portadas: ahi se cambia la imagen de cada pagina");
});
document.getElementById("contenidoForm").addEventListener("submit", saveContenido);
document.getElementById("nuevoContenidoBtn").addEventListener("click", () => {
  resetContenidoForm();
  const form = document.getElementById("contenidoForm");
  form.classList.remove("hidden");
  syncContenidoGrid();
  form.scrollIntoView({ behavior: "smooth", block: "start" });
  if (form.clave) form.clave.focus();
});
syncContenidoGrid();
document.getElementById("contenidoCloseBtn").addEventListener("click", () => {
  cancelContenidoEdit();
  toast("Editor cerrado");
});
document.getElementById("contenidoImageFile").addEventListener("change", function() {
  const preview = document.getElementById("contenidoImagePreview");
  if (!preview) return;
  if (this.files && this.files[0]) {
    const reader = new FileReader();
    reader.onload = (e) => { preview.innerHTML = `<img src="${e.target.result}" style="max-height:80px;border-radius:6px">`; };
    reader.readAsDataURL(this.files[0]);
  } else {
    preview.innerHTML = "";
  }
});
document.getElementById("cancelContenidoEditBtn").addEventListener("click", cancelContenidoEdit);
document.getElementById("contenidoVistaFilter").addEventListener("change", () => {
  state.filtroZona = null;
  renderContenido();
  renderMapa();
});
const bannerVistaFilterEl = document.getElementById("bannerVistaFilter");
if (bannerVistaFilterEl) {
  bannerVistaFilterEl.addEventListener("change", renderBanners);
}
document.getElementById("contenidoSearch").addEventListener("input", renderContenido);
document.getElementById("mapaChips").addEventListener("click", (event) => {
  const chip = event.target.closest(".mapa-chip");
  if (!chip) return;
  document.getElementById("contenidoVistaFilter").value = chip.dataset.vista;
  state.filtroZona = null;
  renderContenido();
  renderMapa();
});
document.getElementById("mapaZonas").addEventListener("click", (event) => {
  const bloque = event.target.closest(".mapa-bloque");
  if (!bloque) return;
  const accion = bloque.dataset.accion || "zona";
  const vista = bloque.dataset.vista || "";
  const zona = bloque.dataset.zona || "";

  /* BANNER -> siempre la seccion Portadas:
     home/tienda  -> carrusel (tabla de imagenes)
     nosotros/contacto -> portada fija: abre el editor de esa portada */
  if (accion === "banner") {
    const carrusel = vista === "home" || vista === "tienda";
    showView("banners");
    if (carrusel) {
      const sel = document.getElementById("bannerVistaFilter");
      if (sel) sel.value = vista;
      renderBanners();
      const tabla = document.getElementById("bannerTable");
      if (tabla) tabla.scrollIntoView({ behavior: "smooth", block: "start" });
      toast("Portadas - carrusel de " + nombrePagina(vista));
    } else {
      renderBanners();
      editarPortada(vista);
    }
    return;
  }

  /* PIE -> el contenido vive en la vista footer */
  if (accion === "pie") {
    document.getElementById("contenidoVistaFilter").value = "footer";
    state.filtroZona = null;
    showView("contenido");
    renderContenido();
    renderMapa();
    toast("Pie de pagina: textos comunes a todas las paginas");
    return;
  }

  /* ZONA FIJA -> no hay textos que editar, pero decimos donde se gestiona */
  if (accion === "visual") {
    const ir = bloque.dataset.ir;
    if (ir) {
      showView(ir);
      toast("Seccion " + (bloque.dataset.donde || ir) + ": ahi se gestiona esa zona");
    } else {
      const titulo = bloque.querySelector("strong");
      toast((titulo ? titulo.textContent : "Zona") + ": es una zona visual, no tiene textos editables");
    }
    return;
  }

  /* ZONA EDITABLE -> filtra la tabla a esa zona */
  document.getElementById("contenidoVistaFilter").value = vista;
  if (state.filtroZona && state.filtroZona.vista === vista && state.filtroZona.zona === zona) {
    state.filtroZona = null;
  } else {
    state.filtroZona = { vista, zona };
  }
  renderContenido();
  renderMapa();
});
const formContenidoSync = document.getElementById("contenidoForm");
if (formContenidoSync && formContenidoSync.clave) {
  formContenidoSync.clave.addEventListener("input", () => {
    resaltarZona(formContenidoSync.vista.value, formContenidoSync.clave.value.trim());
  });
  formContenidoSync.vista.addEventListener("change", () => {
    resaltarZona(formContenidoSync.vista.value, formContenidoSync.clave.value.trim());
  });
}
document.getElementById("promoForm").addEventListener("submit", savePromo);
document.getElementById("cancelPromoEditBtn").addEventListener("click", cancelPromoEdit);
document.getElementById("promoTipo").addEventListener("change", renderPromoReferencias);

/* El formulario de Promociones esta oculto por defecto (desplegable):
   solo aparece al pulsar "Nueva promocion" o "Editar" en la tabla. */
function syncPromoGrid() {
  const form = document.getElementById("promoForm");
  const grid = document.getElementById("promoGrid");
  if (!form || !grid) return;
  const visible = !form.classList.contains("hidden");
  grid.classList.toggle("solo-tabla", !visible);
}

function abrirPromoForm() {
  const form = document.getElementById("promoForm");
  form.classList.remove("hidden");
  syncPromoGrid();
  form.scrollIntoView({ behavior: "smooth", block: "start" });
}

function cerrarPromoForm() {
  const form = document.getElementById("promoForm");
  form.classList.add("hidden");
  syncPromoGrid();
}

document.getElementById("nuevaPromoBtn").addEventListener("click", () => {
  resetPromoForm();
  abrirPromoForm();
  const f = document.getElementById("promoForm");
  if (f.nombre) f.nombre.focus();
});
document.getElementById("promoCloseBtn").addEventListener("click", () => {
  cancelPromoEdit();
  cerrarPromoForm();
  toast("Formulario cerrado");
});
syncPromoGrid();

async function loadData() {
  if (!authToken) {
    showLogin();
    return;
  }
  setStatus("Cargando datos...");
  try {
    const [resumen, productos, ventas, envios, usuarios, clientes, categorias, roles, banners, contenido, promociones] = await Promise.all([
      getJson("/api/dashboard/resumen"),
      getJson("/api/productos"),
      getJson("/api/ventas"),
      getJson("/api/envios"),
      getJson("/api/usuarios"),
      getJson("/api/clientes"),
      getJson("/api/categorias"),
      getJson("/api/roles"),
      getJson("/api/admin/banners"),
      getJson("/api/admin/contenido"),
      getJson("/api/admin/promociones")
    ]);

    state.resumen = resumen;
    state.productos = productos;
    state.ventas = ventas;
    state.envios = envios;
    state.usuarios = usuarios;
    state.clientes = clientes;
    state.categorias = categorias;
    state.roles = roles;
    state.banners = banners;
    state.contenido = contenido;
    state.promociones = promociones;

    /* Detalle de ventas (producto y cantidad de cada venta): se pide
       aparte y a prueba de fallos, para que un error aqui no tumbe el
       panel entero. Alimenta el grafico de "Productos mas vendidos". */
    try {
      state.detalles = await getJson("/api/detalles-venta");
    } catch (detalleError) {
      state.detalles = [];
      console.warn("No se pudo cargar el detalle de ventas:", detalleError.message);
    }

    render();
    setStatus("Datos actualizados");
  } catch (error) {
    if (error.message.includes("401") || error.message.includes("403")) {
      logout();
      toast("Sesion expirada. Vuelve a iniciar sesion.");
      return;
    }
    setStatus("No se pudo conectar con la API");
    toast("No se pudo conectar con la API. Revisa que Spring Boot este corriendo.");
    console.error(error);
  }
}

async function getJson(url) {
  const response = await fetch(url, authOptions());
  if (!response.ok) {
    throw new Error(`Error ${response.status} en ${url}`);
  }
  return response.json();
}

async function sendJson(url, method, body) {
  const response = await fetch(url, {
    method,
    headers: authHeaders(),
    body: JSON.stringify(body)
  });
  if (!response.ok) {
    throw new Error(`Error ${response.status} en ${url}`);
  }
  return response.status === 204 ? null : response.json();
}

function render() {
  renderSelects();
  renderMetrics();
  renderIndice();
  renderDashboardGraficas();
  renderFeaturedProducts();
  renderProducts();
  renderSales();
  renderClients();
  renderShippings();
  renderUsers();
  renderCategories();
  renderBanners();
  renderContenido();
  renderMapa();
  renderPromociones();
}

function showView(viewName) {
  document.querySelectorAll(".nav-item").forEach((item) => {
    item.classList.toggle("active", item.dataset.view === viewName);
  });
  document.querySelectorAll(".view").forEach((view) => {
    view.classList.toggle("active", view.id === viewName);
  });

  const metrics = document.getElementById("metrics");
  if (metrics) {
    metrics.style.display = viewName === "dashboard" ? "" : "none";
  }
}

function renderSelects() {
  setOptions("productCategory", state.categorias, "idCategoria", "nombre");
  setOptions("userRole", state.roles, "idRol", "nombreRol");
  setOptions("saleClient", state.clientes.filter((client) => client.estado === "ACTIVO"), "idCliente", fullName);
  setOptions("saleSeller", state.usuarios.filter((user) => user.estado === "ACTIVO"), "idUsuario", fullName);
  setOptions("shippingSale", state.ventas, "idVenta", (venta) => `Venta #${venta.idVenta} - ${fullName(venta.cliente)}`);
}

function setOptions(id, items, valueKey, labelKey) {
  const select = document.getElementById(id);
  select.innerHTML = items.map((item) => {
    const label = typeof labelKey === "function" ? labelKey(item) : item[labelKey];
    return `<option value="${item[valueKey]}">${label}</option>`;
  }).join("");
}

function renderMetrics() {
  const resumen = state.resumen || {};
  const totalVentas = Number(resumen.totalVentas || 0);

  document.getElementById("metrics").innerHTML = [
    metric("Productos", resumen.productos || 0),
    metric("Stock total", resumen.stockTotal || 0),
    metric("Ventas", currency.format(totalVentas)),
    metric("Usuarios activos", resumen.usuariosActivos || 0),
    metric("Clientes activos", resumen.clientesActivos || 0),
    metric("Categorias", state.categorias.length),
    metric("Envios activos", resumen.enviosActivos || 0),
    metric("Ticket promedio", currency.format(state.ventas.length ? totalVentas / state.ventas.length : 0)),
    /* Bajo stock: se calcula aqui con MISMO umbral que la alerta de
       Productos (STOCK_BAJO). El backend sigue mandando bajoStock con
       umbral <= 5 y por eso el panel salia en 0. */
    metric("Bajo stock", state.productos.filter((producto) => (Number(producto.stock) || 0) <= STOCK_BAJO).length)
  ].join("");
}

function metric(label, value) {
  return `<article class="metric"><span>${label}</span><strong>${value}</strong></article>`;
}

/* ── DASHBOARD: indice del sistema + graficas ── */
const MESES_CORTO = ["Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"];
const moneyCompacto = new Intl.NumberFormat("es-PE", { notation: "compact", maximumFractionDigits: 1 });

/* Indice general: accesos rapidos a cada seccion del panel */
function renderIndice() {
  const cont = document.getElementById("indiceSistema");
  if (!cont) return;

  const secciones = [
    { vista: "productos",   nombre: "Productos",   desc: "Catalogo, precios y stock",        n: state.productos.length },
    { vista: "categorias",  nombre: "Categorias",  desc: "Como se agrupan los productos",    n: state.categorias.length },
    { vista: "ventas",      nombre: "Ventas",      desc: "Pedidos y estados de pago",        n: state.ventas.length },
    { vista: "clientes",    nombre: "Clientes",    desc: "Compradores y contacto",           n: state.clientes.length },
    { vista: "envios",      nombre: "Envios",      desc: "Ruta y entregas",                  n: state.envios.length },
    { vista: "usuarios",    nombre: "Usuarios",    desc: "Cuentas del panel",                n: state.usuarios.length },
    { vista: "banners",     nombre: "Portadas",    desc: "Imagenes de cada pagina",          n: state.banners.length },
    { vista: "contenido",   nombre: "Contenido",   desc: "Textos del sitio",                 n: state.contenido.length },
    { vista: "promociones", nombre: "Promociones", desc: "Descuentos activos",               n: state.promociones.length }
  ];

  cont.innerHTML = secciones.map((s) => `
    <button class="indice-tarjeta" type="button" onclick="showView('${s.vista}')" title="Ir a ${s.nombre}">
      <span class="indice-nombre">${s.nombre}</span>
      <span class="indice-desc">${s.desc}</span>
      <span class="indice-n">${s.n}</span>
    </button>`).join("");
}

function renderDashboardGraficas() {
  renderGananciaMensual();
  renderTopProductos();
  renderTopClientes();
}

/* Ganancias mes por mes de los ultimos 12 meses + total del anio */
function renderGananciaMensual() {
  const cont = document.getElementById("graficaMensual");
  const badge = document.getElementById("gananciaAnual");
  if (!cont) return;

  const hoy = new Date();
  const anioActual = hoy.getFullYear();
  const meses = [];
  for (let i = 11; i >= 0; i--) {
    const d = new Date(anioActual, hoy.getMonth() - i, 1);
    meses.push({
      clave: `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`,
      etiqueta: MESES_CORTO[d.getMonth()],
      total: 0
    });
  }

  let totalAnio = 0;
  let ventasAnio = 0;
  (state.ventas || []).forEach((venta) => {
    const fecha = String(venta.fechaVenta || "").slice(0, 7);
    const monto = Number(venta.total) || 0;
    if (fecha.startsWith(String(anioActual))) {
      totalAnio += monto;
      ventasAnio += 1;
    }
    const mes = meses.find((m) => m.clave === fecha);
    if (mes) mes.total += monto;
  });

  if (badge) badge.textContent = `${anioActual}: ${currency.format(totalAnio)}`;

  const maximo = Math.max(...meses.map((m) => m.total), 0);
  if (!maximo) {
    cont.innerHTML = `<div class="grafica-vacia">Todavia no hay ventas registradas en los ultimos 12 meses.<br><small>En cuanto entren ventas, aqui veras la ganancia mes por mes.</small></div>`;
    return;
  }

  cont.innerHTML = `
    <div class="barras">
      ${meses.map((m) => {
        const altura = Math.max(Math.round((m.total / maximo) * 100), 2);
        return `
        <div class="barra-col${m.total ? "" : " sin-dato"}" title="${m.etiqueta}: ${currency.format(m.total)}">
          <span class="barra-valor">${m.total ? moneyCompacto.format(m.total) : "0"}</span>
          <div class="barra" style="height:${altura}%"></div>
          <span class="barra-mes">${m.etiqueta}</span>
        </div>`;
      }).join("")}
    </div>
    <p class="grafica-nota">${ventasAnio} venta${ventasAnio === 1 ? "" : "s"} en ${anioActual} · total ${currency.format(totalAnio)}</p>`;
}

/* Productos mas vendidos (por unidades), con el ingreso que generaron */
function renderTopProductos() {
  const cont = document.getElementById("topProductos");
  if (!cont) return;

  const mapa = new Map();
  (state.detalles || []).forEach((detalle) => {
    const id = detalle.producto?.idProducto;
    if (!id) return;
    const reg = mapa.get(id) || { producto: detalle.producto, cantidad: 0, ingreso: 0 };
    reg.cantidad += Number(detalle.cantidad) || 0;
    reg.ingreso += Number(detalle.subtotal) || 0;
    mapa.set(id, reg);
  });

  const lista = [...mapa.values()].sort((a, b) => b.cantidad - a.cantidad).slice(0, 5);
  if (!lista.length) {
    cont.innerHTML = emptyPanel("Aun no hay productos vendidos");
    return;
  }

  const maximo = lista[0].cantidad || 1;
  cont.innerHTML = lista.map((item, i) => `
    <article class="rank-fila">
      <span class="rank-pos">${i + 1}</span>
      <img src="${item.producto.imagen || fallbackImage()}" alt="${item.producto.nombre}">
      <div class="rank-info">
        <span class="rank-nombre">${item.producto.nombre}</span>
        <span class="rank-barra"><span style="width:${Math.max(Math.round((item.cantidad / maximo) * 100), 4)}%"></span></span>
      </div>
      <span class="rank-dato"><strong>${item.cantidad} ud${item.cantidad === 1 ? "" : "s"}</strong><small>${currency.format(item.ingreso)}</small></span>
    </article>`).join("");
}

/* Clientes que mas compran, por dinero total gastado */
function renderTopClientes() {
  const cont = document.getElementById("topClientes");
  if (!cont) return;

  const mapa = new Map();
  (state.ventas || []).forEach((venta) => {
    const id = venta.cliente?.idCliente;
    if (!id) return;
    const reg = mapa.get(id) || { cliente: venta.cliente, compras: 0, total: 0 };
    reg.compras += 1;
    reg.total += Number(venta.total) || 0;
    mapa.set(id, reg);
  });

  const lista = [...mapa.values()].sort((a, b) => b.total - a.total).slice(0, 5);
  if (!lista.length) {
    cont.innerHTML = emptyPanel("Todavia no hay clientes con compras");
    return;
  }

  const maximo = lista[0].total || 1;
  cont.innerHTML = lista.map((item, i) => {
    const iniciales = fullName(item.cliente).split(" ").map((p) => p[0] || "").slice(0, 2).join("").toUpperCase();
    return `
    <article class="rank-fila">
      <span class="rank-pos">${i + 1}</span>
      <span class="rank-avatar">${iniciales}</span>
      <div class="rank-info">
        <span class="rank-nombre">${fullName(item.cliente)}</span>
        <span class="rank-barra"><span style="width:${Math.max(Math.round((item.total / maximo) * 100), 4)}%"></span></span>
      </div>
      <span class="rank-dato"><strong>${currency.format(item.total)}</strong><small>${item.compras} compra${item.compras === 1 ? "" : "s"}</small></span>
    </article>`;
  }).join("");
}

function renderFeaturedProducts() {
  const featured = [...state.productos].sort((a, b) => Number(b.precio || 0) - Number(a.precio || 0)).slice(0, 4);
  document.getElementById("featuredProducts").innerHTML = featured.map((producto) => `
    <article class="row-card">
      <img src="${producto.imagen || fallbackImage()}" alt="${producto.nombre}">
      <div>
        <strong>${producto.nombre}</strong>
        <p>${producto.marca || "Sin marca"} - ${producto.codigoSku}</p>
      </div>
      <span class="price">${currency.format(producto.precio || 0)}</span>
    </article>
  `).join(emptyRow("No hay productos registrados"));
}

/* Stock bajo: umbral elegido por el usuario (<= 10) */
const STOCK_BAJO = 10;

function renderProducts() {
  const query = document.getElementById("productSearch").value.trim().toLowerCase();
  const filtro = document.getElementById("productFilter") ? document.getElementById("productFilter").value : "";

  let productos = state.productos.filter((producto) => {
    return [producto.nombre, producto.codigoSku, producto.marca, producto.categoria?.nombre]
      .join(" ")
      .toLowerCase()
      .includes(query);
  });

  if (filtro === "ACTIVO" || filtro === "INACTIVO") {
    productos = productos.filter((producto) => producto.estado === filtro);
  } else if (filtro === "STOCK_BAJO") {
    productos = productos.filter((producto) => Number(producto.stock) <= STOCK_BAJO);
  }

  renderStockAlert();

  document.getElementById("productCards").innerHTML = productos.length ? productos.map((producto) => {
    const stock = Number(producto.stock) || 0;
    const bajo = stock <= STOCK_BAJO;
    const editando = state.editingProductId === producto.idProducto;
    return `
    <article class="card product-card-row${bajo ? " stock-bajo" : ""}${editando ? " editando" : ""}">
      <img src="${producto.imagen || fallbackImage()}" alt="${producto.nombre}">
      <div class="card-body">
        <div class="card-meta">
          ${stateBadge(producto.estado)}
          <span class="badge">${producto.categoria?.nombre || "Sin categoria"}</span>
          ${bajo ? `<span class="badge warn" title="Quedan ${stock} unidades (umbral ${STOCK_BAJO})">⚠ Stock bajo: ${stock}</span>` : ""}
        </div>
        <h3>${producto.nombre}</h3>
        <p>${producto.descripcion || "Sin descripcion"}</p>
        <p><strong>SKU:</strong> ${producto.codigoSku}</p>
        <p><strong>Marca:</strong> ${producto.marca || "-"}</p>
        <p${bajo ? ' class="stock-numero-bajo"' : ""}><strong>Stock:</strong> ${stock}</p>
        <strong class="price">${currency.format(producto.precio || 0)}</strong>
        ${menuAcciones("prod-" + producto.idProducto, `
          <button class="menu-item" onclick="editProduct(${producto.idProducto})">Editar</button>
          ${statusMenuItem("Product", producto.idProducto, producto.estado)}
        `)}
      </div>
    </article>`;
  }).join("") : emptyPanel(filtro === "STOCK_BAJO"
    ? "Ningun producto tiene stock bajo (menor o igual a " + STOCK_BAJO + ")"
    : (filtro ? "No hay productos " + (filtro === "ACTIVO" ? "activos" : "inactivos") + " para este filtro" : "No hay productos para mostrar"));
}

/* Alerta de stock bajo: avisa arriba y permite filtrar de un clic */
function renderStockAlert() {
  const caja = document.getElementById("stockAlert");
  if (!caja) return;
  const bajos = state.productos.filter((p) => (Number(p.stock) || 0) <= STOCK_BAJO);
  if (!bajos.length) {
    caja.classList.add("hidden");
    caja.innerHTML = "";
    return;
  }
  const sinStock = bajos.filter((p) => Number(p.stock) === 0).length;
  caja.classList.remove("hidden");
  caja.innerHTML = `
    <span class="stock-alert-ico">⚠️</span>
    <span>
      <strong>${bajos.length} producto${bajos.length > 1 ? "s" : ""} con stock bajo</strong>
      <small>Se considera stock bajo cuando hay ${STOCK_BAJO} unidades o menos.${sinStock ? ` ${sinStock} sin stock.` : ""}</small>
    </span>
    <button class="mini-btn warn" type="button" id="stockAlertBtn">Ver los ${bajos.length}</button>`;
  const btn = document.getElementById("stockAlertBtn");
  if (btn) {
    btn.addEventListener("click", () => {
      document.getElementById("productFilter").value = "STOCK_BAJO";
      renderProducts();
      toast("Filtro aplicado: stock bajo");
    });
  }
}

function renderSales() {
  document.getElementById("salesRows").innerHTML = state.ventas.map((venta) => `
    <tr>
      <td>#${venta.idVenta}</td>
      <td>${fullName(venta.cliente)}</td>
      <td>${formatDate(venta.fechaVenta)}</td>
      <td>${stateBadge(venta.estado)}</td>
      <td>${currency.format(venta.total || 0)}</td>
      <td>
        ${menuAcciones("venta-" + venta.idVenta, `
          <button class="menu-item" onclick="updateSaleStatus(${venta.idVenta}, 'PAGADA')">Pagar</button>
          <button class="menu-item danger" onclick="updateSaleStatus(${venta.idVenta}, 'CANCELADA')">Cancelar</button>
        `)}
      </td>
    </tr>
  `).join(emptyRow("No hay ventas registradas"));

  document.getElementById("latestSales").innerHTML = state.ventas.slice(0, 6).map((venta) => `
    <tr>
      <td>#${venta.idVenta}</td>
      <td>${fullName(venta.cliente)}</td>
      <td>${stateBadge(venta.estado)}</td>
      <td>${currency.format(venta.total || 0)}</td>
    </tr>
  `).join(emptyRow("No hay ventas registradas"));
}

function renderClients() {
  document.getElementById("clientRows").innerHTML = state.clientes.map((cliente) => `
    <tr>
      <td>#${cliente.idCliente}</td>
      <td>${fullName(cliente)}</td>
      <td>${cliente.correo || "-"}</td>
      <td>${cliente.telefono || "-"}</td>
      <td>${stateBadge(cliente.estado)}</td>
      <td>
        ${menuAcciones("cli-" + cliente.idCliente, `
          <button class="menu-item" onclick="showClientHistory(${cliente.idCliente})">Historial</button>
          ${statusMenuItem("Client", cliente.idCliente, cliente.estado)}
        `)}
      </td>
    </tr>
  `).join(emptyRow("No hay clientes registrados"));
}

function renderShippings() {
  document.getElementById("shippingRows").innerHTML = state.envios.map((envio) => `
    <tr>
      <td>#${envio.idEnvio}</td>
      <td>#${envio.venta?.idVenta || "-"}</td>
      <td>${envio.direccionEntrega}</td>
      <td>${envio.distrito}</td>
      <td>${stateBadge(envio.estadoEnvio)}</td>
      <td>${currency.format(envio.costoEnvio || 0)}</td>
      <td>
        ${menuAcciones("env-" + envio.idEnvio, `
          <button class="menu-item warn" onclick="updateShippingStatus(${envio.idEnvio}, 'EN CAMINO')">En camino</button>
          <button class="menu-item" onclick="updateShippingStatus(${envio.idEnvio}, 'ENTREGADO')">Entregado</button>
          <button class="menu-item danger" onclick="updateShippingStatus(${envio.idEnvio}, 'CANCELADO')">Cancelar</button>
        `)}
      </td>
    </tr>
  `).join(emptyRow("No hay envios registrados"));
}

function renderUsers() {
  document.getElementById("userRows").innerHTML = state.usuarios.map((usuario) => `
    <tr>
      <td>#${usuario.idUsuario}</td>
      <td>${fullName(usuario)}</td>
      <td>${usuario.correo}</td>
      <td>${usuario.rol?.nombreRol || "-"}</td>
      <td>${stateBadge(usuario.estado)}</td>
      <td>
        ${menuAcciones("usr-" + usuario.idUsuario, `
          <button class="menu-item danger" onclick="disableUser(${usuario.idUsuario})">Desactivar</button>
        `)}
      </td>
    </tr>
  `).join(emptyRow("No hay usuarios registrados"));
}

function renderCategories() {
  document.getElementById("categoryRows").innerHTML = state.categorias.map((categoria) => `
    <tr>
      <td>#${categoria.idCategoria}</td>
      <td>${categoria.imagenUrl ? `<img src="${categoria.imagenUrl}" alt="${categoria.nombre}" style="width:48px;height:48px;object-fit:cover;border-radius:6px">` : '<span class="muted">Sin imagen</span>'}</td>
      <td>${categoria.nombre}</td>
      <td>${(categoria.descripcion || "-").substring(0, 40)}${(categoria.descripcion || "").length > 40 ? "..." : ""}</td>
      <td>${categoria.orden || 0}</td>
      <td>${stateBadge(categoria.estado)}</td>
      <td>
        ${menuAcciones("cat-" + categoria.idCategoria, `
          <button class="menu-item" onclick="editCategory(${categoria.idCategoria})">Editar</button>
          <button class="menu-item danger" onclick="disableCategory(${categoria.idCategoria})">Desactivar</button>
        `)}
      </td>
    </tr>
  `).join(emptyRow("No hay categorias registradas"));
}

async function saveProduct(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const idProducto = form.get("idProducto");
  const currentProduct = idProducto
    ? state.productos.find((producto) => producto.idProducto === Number(idProducto))
    : null;
  const producto = {
    categoria: { idCategoria: Number(form.get("categoria")) },
    codigoSku: form.get("codigoSku"),
    nombre: form.get("nombre"),
    marca: form.get("marca"),
    precio: Number(form.get("precio")),
    stock: Number(form.get("stock")),
    imagen: form.get("imagen") || fallbackImage(),
    imagenes: JSON.stringify(galeriaUrls()),
    descripcion: form.get("descripcion"),
    estado: currentProduct?.estado || "ACTIVO"
  };
  if (idProducto) {
    await saveAndRefresh(`/api/productos/${idProducto}`, "PUT", producto, "Producto actualizado");
    cancelProductEdit();
    cerrarProductoForm();
    return;
  }
  await saveAndRefresh("/api/productos", "POST", producto, "Producto guardado");
  resetProductForm();
  cerrarProductoForm();
}

function editProduct(id) {
  const producto = state.productos.find((item) => item.idProducto === id);
  if (!producto) {
    toast("Producto no encontrado");
    return;
  }

  const form = document.getElementById("productForm");
  form.idProducto.value = producto.idProducto;
  form.categoria.value = producto.categoria?.idCategoria || "";
  form.codigoSku.value = producto.codigoSku || "";
  form.nombre.value = producto.nombre || "";
  form.marca.value = producto.marca || "";
  form.precio.value = producto.precio || 0;
  form.stock.value = producto.stock || 0;
  form.imagen.value = producto.imagen || "";
  form.descripcion.value = producto.descripcion || "";
  document.getElementById("productGallery").value = galeriaATexto(producto.imagenes);
  renderGaleriaPreview();

  state.editingProductId = producto.idProducto;
  document.getElementById("productFormTitle").textContent = `Editando #${producto.idProducto} · ${producto.nombre}`;
  document.getElementById("productSubmitBtn").textContent = "Actualizar producto";
  document.getElementById("cancelProductEditBtn").classList.remove("hidden");
  renderProducts();
  abrirProductoForm();
  toast(`Editando: ${producto.nombre}`);
}

function cancelProductEdit() {
  state.editingProductId = null;
  resetProductForm();
  renderProducts();
}

function resetProductForm() {
  const form = document.getElementById("productForm");
  form.reset();
  form.idProducto.value = "";
  document.getElementById("productFormTitle").textContent = "Nuevo producto";
  document.getElementById("productSubmitBtn").textContent = "Guardar producto";
  document.getElementById("cancelProductEditBtn").classList.add("hidden");
  renderGaleriaPreview();
}

/* ── Galeria de imagenes: varias imagenes del mismo producto ── */
function galeriaATexto(valor) {
  if (!valor) return "";
  if (Array.isArray(valor)) return valor.join("\n");
  try {
    const parsed = JSON.parse(valor);
    return Array.isArray(parsed) ? parsed.join("\n") : String(valor);
  } catch {
    /* formato legado: URLs separadas por coma o salto de linea */
    return String(valor).split(/[\n,]+/).join("\n");
  }
}

function galeriaUrls() {
  const campo = document.getElementById("productGallery");
  if (!campo) return [];
  return campo.value.split("\n").map((u) => u.trim()).filter(Boolean);
}

function renderGaleriaPreview() {
  const caja = document.getElementById("productGalleryPreview");
  if (!caja) return;
  const urls = galeriaUrls();
  caja.innerHTML = urls.length
    ? urls.map((url, i) => `
        <div class="galeria-item">
          <img src="${url}" alt="Imagen ${i + 1}" loading="lazy">
          <button type="button" class="galeria-quitar" title="Quitar imagen" data-url="${url}">&#10005;</button>
        </div>`).join("")
    : `<span class="galeria-vacia">Aun no hay imagenes extra: la imagen principal se muestra aparte.</span>`;

  caja.querySelectorAll(".galeria-quitar").forEach((btn) => {
    btn.addEventListener("click", () => {
      const url = btn.dataset.url;
      const campo = document.getElementById("productGallery");
      campo.value = campo.value
        .split("\n")
        .map((u) => u.trim())
        .filter((u) => u && u !== url)
        .join("\n");
      renderGaleriaPreview();
    });
  });
}

async function subirGaleria(archivos) {
  const campo = document.getElementById("productGallery");
  if (!campo || !archivos.length) return;
  toast(`Subiendo ${archivos.length} imagen(es)...`);
  try {
    const urls = [];
    const headers = {};
    if (authToken) headers.Authorization = `Bearer ${authToken}`;
    for (const file of archivos) {
      const fd = new FormData();
      fd.append("file", file);
      const response = await fetch("/api/admin/upload", { method: "POST", headers, body: fd });
      if (!response.ok) throw new Error("Error al subir imagen");
      const data = await response.json();
      if (data.url) urls.push(data.url);
    }
    if (urls.length) {
      const actuales = campo.value.split("\n").map((u) => u.trim()).filter(Boolean);
      campo.value = [...actuales, ...urls].join("\n");
      renderGaleriaPreview();
      toast(`${urls.length} imagen(es) agregada(s) a la galeria`);
    } else {
      toast("El servidor no devolvio la URL de la imagen");
    }
  } catch (error) {
    toast(error.message || "No se pudo subir la imagen");
  }
}

document.getElementById("productGallery")?.addEventListener("input", renderGaleriaPreview);
document.getElementById("productGalleryFile")?.addEventListener("change", (event) => {
  subirGaleria([...event.target.files]);
  event.target.value = "";
});

async function createCategory(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);

  let imagenUrl = form.get("imagenUrl");
  const fileInput = document.getElementById("categoryImageFile");
  if (fileInput && fileInput.files.length > 0) {
    try {
      const uploadForm = new FormData();
      uploadForm.append("file", fileInput.files[0]);
      const uploadHeaders = {};
      if (authToken) uploadHeaders.Authorization = `Bearer ${authToken}`;
      const response = await fetch("/api/admin/upload", {
        method: "POST",
        headers: uploadHeaders,
        body: uploadForm
      });
      if (!response.ok) throw new Error("Error al subir imagen");
      const data = await response.json();
      imagenUrl = data.url;
    } catch (error) {
      toast("Error al subir la imagen");
      console.error(error);
      return;
    }
  }

  const idCategoria = form.get("idCategoria");
  const categoria = {
    nombre: form.get("nombre"),
    descripcion: form.get("descripcion"),
    imagenUrl: imagenUrl,
    orden: Number(form.get("orden") || 0),
    estado: idCategoria
      ? (state.categorias.find(c => c.idCategoria === Number(idCategoria))?.estado || "ACTIVO")
      : "ACTIVO"
  };

  if (idCategoria) {
    await saveAndRefresh(`/api/categorias/${idCategoria}`, "PUT", categoria, "Categoria actualizada");
    cancelCategoryEdit();
    cerrarForm("categoryForm", "categoryGrid");
    return;
  }
  await saveAndRefresh("/api/categorias", "POST", categoria, "Categoria guardada");
  event.currentTarget.reset();
  document.getElementById("categoryImagePreview").innerHTML = "";
  cerrarForm("categoryForm", "categoryGrid");
}

function editCategory(id) {
  const categoria = state.categorias.find((item) => item.idCategoria === id);
  if (!categoria) {
    toast("Categoria no encontrada");
    return;
  }

  const form = document.getElementById("categoryForm");
  form.idCategoria.value = categoria.idCategoria;
  form.nombre.value = categoria.nombre || "";
  form.descripcion.value = categoria.descripcion || "";
  form.imagenUrl.value = categoria.imagenUrl || "";
  form.orden.value = categoria.orden || 0;

  const preview = document.getElementById("categoryImagePreview");
  preview.innerHTML = categoria.imagenUrl ? `<img src="${categoria.imagenUrl}" style="max-height:80px;border-radius:6px">` : "";

  document.getElementById("categoryFormTitle").textContent = `Editando #${categoria.idCategoria} · ${categoria.nombre}`;
  document.getElementById("categorySubmitBtn").textContent = "Actualizar categoria";
  document.getElementById("cancelCategoryEditBtn").classList.remove("hidden");
  abrirForm("categoryForm", "categoryGrid");
  toast(`Editando: ${categoria.nombre}`);
}

function cancelCategoryEdit() {
  const form = document.getElementById("categoryForm");
  form.reset();
  form.idCategoria.value = "";
  document.getElementById("categoryImagePreview").innerHTML = "";
  document.getElementById("categoryFormTitle").textContent = "Nueva categoria";
  document.getElementById("categorySubmitBtn").textContent = "Guardar categoria";
  document.getElementById("cancelCategoryEditBtn").classList.add("hidden");
}

async function createUser(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  await saveAndRefresh("/api/usuarios", "POST", {
    rol: { idRol: Number(form.get("rol")) },
    nombres: form.get("nombres"),
    apellidos: form.get("apellidos"),
    correo: form.get("correo"),
    telefono: form.get("telefono"),
    contrasena: form.get("contrasena"),
    estado: "ACTIVO"
  }, "Usuario guardado");
  event.currentTarget.reset();
  cerrarForm("userForm", "userGrid");
}

async function createClient(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  await saveAndRefresh("/api/clientes", "POST", {
    nombres: form.get("nombres"),
    apellidos: form.get("apellidos"),
    correo: form.get("correo"),
    telefono: form.get("telefono"),
    direccion: form.get("direccion"),
    estado: "ACTIVO"
  }, "Cliente guardado");
  event.currentTarget.reset();
  cerrarForm("clientForm", "clientGrid");
}

async function createSale(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  await saveAndRefresh("/api/ventas", "POST", {
    cliente: { idCliente: Number(form.get("cliente")) },
    vendedor: { idUsuario: Number(form.get("vendedor")) },
    total: Number(form.get("total")),
    estado: form.get("estado")
  }, "Venta registrada");
  event.currentTarget.reset();
  cerrarForm("saleForm", "saleGrid");
}

async function createShipping(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  await saveAndRefresh("/api/envios", "POST", {
    venta: { idVenta: Number(form.get("venta")) },
    direccionEntrega: form.get("direccionEntrega"),
    distrito: form.get("distrito"),
    costoEnvio: Number(form.get("costoEnvio")),
    estadoEnvio: form.get("estadoEnvio")
  }, "Envio registrado");
  event.currentTarget.reset();
  cerrarForm("shippingForm", "shippingGrid");
}

async function updateSaleStatus(id, estado) {
  await saveAndRefresh(`/api/ventas/${id}/estado`, "PATCH", { estado }, "Estado de venta actualizado");
}

async function updateShippingStatus(id, estadoEnvio) {
  await saveAndRefresh(`/api/envios/${id}/estado`, "PATCH", { estadoEnvio }, "Estado de envio actualizado");
}

async function disableProduct(id) {
  await updateProductStatus(id, "INACTIVO");
}

async function activateProduct(id) {
  await updateProductStatus(id, "ACTIVO");
}

async function updateProductStatus(id, estado) {
  await saveAndRefresh(`/api/productos/${id}/estado`, "PATCH", { estado }, "Estado de producto actualizado");
}

async function disableUser(id) {
  await saveAndRefresh(`/api/usuarios/${id}`, "DELETE", null, "Usuario desactivado");
}

async function disableClient(id) {
  await updateClientStatus(id, "INACTIVO");
}

async function activateClient(id) {
  await updateClientStatus(id, "ACTIVO");
}

async function updateClientStatus(id, estado) {
  await saveAndRefresh(`/api/clientes/${id}/estado`, "PATCH", { estado }, "Estado de cliente actualizado");
}

async function showClientHistory(id) {
  const ventas = await getJson(`/api/ventas/cliente/${id}`);
  toast(`Cliente con ${ventas.length} venta(s) registradas`);
}

async function disableCategory(id) {
  await saveAndRefresh(`/api/categorias/${id}`, "DELETE", null, "Categoria desactivada");
}

async function saveAndRefresh(url, method, body, message) {
  try {
    if (method === "DELETE") {
      const response = await fetch(url, { method, ...authOptions() });
      if (!response.ok) {
        throw new Error(`Error ${response.status} en ${url}`);
      }
    } else {
      await sendJson(url, method, body);
    }
    toast(message);
    await loadData();
  } catch (error) {
    toast("No se pudo completar la accion");
    console.error(error);
  }
}

async function login(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  try {
    const response = await fetch("/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        correo: form.get("correo"),
        contrasena: form.get("contrasena")
      })
    });
    if (!response.ok) {
      throw new Error(`Error ${response.status} en login`);
    }
    const data = await response.json();
    authToken = data.token;
    localStorage.setItem("authToken", authToken);
    hideLogin();
    await loadData();
  } catch (error) {
    toast("Credenciales invalidas");
    console.error(error);
  }
}

function logout() {
  authToken = null;
  localStorage.removeItem("authToken");
  showLogin();
  setStatus("Sesion cerrada");
}

function authOptions() {
  return { headers: authHeaders() };
}

function authHeaders() {
  const headers = { "Content-Type": "application/json" };
  if (authToken) {
    headers.Authorization = `Bearer ${authToken}`;
  }
  return headers;
}

function showLogin() {
  document.body.classList.add("locked");
  document.getElementById("loginScreen").classList.add("active");
}

function hideLogin() {
  document.body.classList.remove("locked");
  document.getElementById("loginScreen").classList.remove("active");
}

function stateBadge(value) {
  const normalized = value || "SIN ESTADO";
  const kind = ["PAGADA", "ACTIVO", "ENTREGADO"].includes(normalized)
    ? "ok"
    : ["PENDIENTE", "PREPARACION", "EN CAMINO"].includes(normalized)
      ? "warn"
      : "danger";
  return `<span class="badge ${kind}">${normalized}</span>`;
}

function statusButton(kind, id, estado) {
  if (estado === "ACTIVO") {
    return `<button class="mini-btn danger" onclick="disable${kind}(${id})">Desactivar</button>`;
  }
  return `<button class="mini-btn" onclick="activate${kind}(${id})">Activar</button>`;
}

function statusMenuItem(kind, id, estado) {
  if (estado === "ACTIVO") {
    return `<button class="menu-item danger" onclick="disable${kind}(${id})">Desactivar</button>`;
  }
  return `<button class="menu-item" onclick="activate${kind}(${id})">Activar</button>`;
}

/* ── MENU DESPLEGABLE DE ACCIONES ──
   Un solo boton "⋯" por fila; el menu se posiciona con position:fixed
   para que no lo recorte el overflow de la tabla (.table-wrap). */
function menuAcciones(clave, items) {
  return `
    <div class="actions">
      <button class="menu-toggle" type="button" data-menu="${clave}" title="Mas acciones" aria-label="Mas acciones">&#8943;</button>
      <div class="menu-desplegable hidden" id="menu-${clave}">
        <div class="menu-head">
          <span>Acciones</span>
          <button class="menu-close" type="button" data-menu-close title="Cerrar menu" aria-label="Cerrar menu">&#10005;</button>
        </div>
        <div class="menu-items">${items}</div>
      </div>
    </div>`;
}

function cerrarMenus() {
  document.querySelectorAll(".menu-desplegable:not(.hidden)").forEach((menu) => menu.classList.add("hidden"));
}

function abrirMenu(clave) {
  const menu = document.getElementById("menu-" + clave);
  const btn = document.querySelector(`[data-menu="${clave}"]`);
  if (!menu || !btn) return;
  menu.classList.remove("hidden");
  menu.style.top = "0px";
  menu.style.left = "0px";
  const r = btn.getBoundingClientRect();
  const mw = menu.offsetWidth;
  const mh = menu.offsetHeight;
  let top = r.bottom + 6;
  if (top + mh > window.innerHeight - 8) top = Math.max(8, r.top - mh - 6);
  let left = r.right - mw;
  if (left < 8) left = 8;
  if (left + mw > window.innerWidth - 8) left = window.innerWidth - mw - 8;
  menu.style.top = top + "px";
  menu.style.left = left + "px";
}

document.addEventListener("click", (event) => {
  const toggle = event.target.closest("[data-menu]");
  if (toggle) {
    event.stopPropagation();
    const clave = toggle.dataset.menu;
    const menu = document.getElementById("menu-" + clave);
    const yaAbierto = menu && !menu.classList.contains("hidden");
    cerrarMenus();
    if (menu && !yaAbierto) abrirMenu(clave);
    return;
  }
  if (event.target.closest("[data-menu-close]")) {
    cerrarMenus();
    return;
  }
  if (event.target.closest(".menu-desplegable")) {
    if (event.target.closest(".menu-item")) cerrarMenus();
    return;
  }
  cerrarMenus();
});
document.addEventListener("keydown", (event) => {
  if (event.key === "Escape") cerrarMenus();
});
window.addEventListener("scroll", cerrarMenus, true);

function fullName(usuario) {
  if (!usuario) {
    return "-";
  }
  return `${usuario.nombres || ""} ${usuario.apellidos || ""}`.trim();
}

function formatDate(value) {
  if (!value) {
    return "-";
  }
  return dateFormat.format(new Date(value));
}

function fallbackImage() {
  return "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80";
}

function emptyRow(text) {
  return `<tr><td class="muted" colspan="8">${text}</td></tr>`;
}

function emptyPanel(text) {
  return `<div class="empty-panel">${text}</div>`;
}

function setStatus(text) {
  document.getElementById("statusText").textContent = text;
}

function toast(message) {
  const toastElement = document.getElementById("toast");
  toastElement.textContent = message;
  toastElement.classList.add("show");
  window.clearTimeout(toastElement.timer);
  toastElement.timer = window.setTimeout(() => toastElement.classList.remove("show"), 2800);
}

/* Banners */
function renderBannerHint(filtro) {
  const hint = document.getElementById("bannerHint");
  if (!hint) return;
  if (filtro === "home") {
    hint.innerHTML = "<strong>Estas viendo el carrusel de Inicio</strong> (inicio.html): las imagenes que rotan al entrar al sitio.";
  } else if (filtro === "tienda") {
    hint.innerHTML = "<strong>Estas viendo el carrusel de Tienda</strong> (tienda.html): el hero con imagen, titulo y boton.";
  } else if (filtro === "nosotros" || filtro === "contactanos") {
    hint.innerHTML = `<strong>${nombrePagina(filtro)} usa una sola imagen fija</strong>, sin carrusel. Pulsa Editar en su tarjeta de arriba para cambiarla.`;
  } else {
    hint.innerHTML = "Elige arriba la pagina cuya imagen quieres cambiar: <strong>Inicio</strong> y <strong>Tienda</strong> tienen carrusel; <strong>Nosotros</strong> y <strong>Contacto</strong> tienen una imagen fija.";
  }
}

/* PORTADAS: una tarjeta por pagina.
   Inicio/Tienda = carrusel (tabla de abajo). Nosotros/Contacto = portada
   fija (una sola imagen, vive en Contenido y se edita en flotante). */
const PORTADAS_PAGINA = [
  { vista: "home", archivo: "inicio.html" },
  { vista: "tienda", archivo: "tienda.html" },
  { vista: "nosotros", archivo: "nosotros.html" },
  { vista: "contactanos", archivo: "contactanos.html" }
];

function renderPortadas() {
  const caja = document.getElementById("portadasGrid");
  if (!caja) return;

  caja.innerHTML = PORTADAS_PAGINA.map((p) => {
    const carrusel = p.vista === "home" || p.vista === "tienda";
    let url = "";
    let cantidad = 0;
    let como;

    if (carrusel) {
      const lista = state.banners.filter((b) => (b.pagina || "home") === p.vista && b.activo === "SI");
      cantidad = lista.length;
      url = cantidad ? (lista[0].imagenUrl || "") : "";
      como = cantidad
        ? `${cantidad} imagen${cantidad > 1 ? "es" : ""} que rota${cantidad > 1 ? "n" : ""}`
        : "Sin imagenes en el carrusel";
    } else {
      const items = state.contenido.filter((c) => c.vista === p.vista);
      const img = items.find((c) => c.clave === "imagen_fondo");
      url = (img && (img.valorTexto || img.imagenUrl)) || "";
      cantidad = url ? 1 : 0;
      como = url ? "1 imagen fija" : "Sin imagen de portada";
    }

    const tag = carrusel ? (cantidad ? `${cantidad} IMAGEN${cantidad > 1 ? "ES" : ""}` : "VACIO") : "FIJA";
    const fondo = url ? `background-image:url('${url}')` : "background-color:#1a1a2e";

    return `
      <article class="portada-card${carrusel ? "" : " fija"}">
        <span class="portada-media" style="${fondo}"><span class="mapa-banner-tag">${tag}</span></span>
        <span class="portada-txt">
          <strong>${nombrePagina(p.vista)}</strong>
          <small>${como} · ${p.archivo}</small>
        </span>
        <button class="mini-btn" type="button" data-portada="${p.vista}">Editar</button>
      </article>`;
  }).join("");
}

/* Un solo boton Editar: carrusel -> tabla; portada fija -> editor flotante */
function editarPortada(vista) {
  const carrusel = vista === "home" || vista === "tienda";

  if (carrusel) {
    const sel = document.getElementById("bannerVistaFilter");
    if (sel) sel.value = vista;
    renderBanners();
    const tabla = document.getElementById("bannerTable");
    if (tabla) tabla.scrollIntoView({ behavior: "smooth", block: "start" });
    toast(`Carrusel de ${nombrePagina(vista)}: elige una imagen de la tabla y pulsa Editar`);
    return;
  }

  const items = state.contenido.filter((c) => c.vista === vista);
  const objetivo = items.find((c) => c.clave === "imagen_fondo") || items.find((c) => c.clave === "titulo");
  if (!objetivo) {
    toast(nombrePagina(vista) + " aun no tiene portada registrada en Contenido");
    return;
  }
  editContenido(objetivo.idContenido);
  moverFormContenidoA(document.getElementById("banners"));
  toast(`Portada de ${nombrePagina(vista)}: se esta editando «${etiquetaClave(objetivo.clave)}»`);
}

const portadasGridEl = document.getElementById("portadasGrid");
if (portadasGridEl) {
  portadasGridEl.addEventListener("click", (event) => {
    const btn = event.target.closest("[data-portada]");
    if (btn) editarPortada(btn.dataset.portada);
  });
}

/* Linea de estado sobre la tabla: que se esta mostrando + "Ver todas" */
function renderBannerEstado(filtro, total) {
  const caja = document.getElementById("bannerEstado");
  if (!caja) return;
  if (!filtro) {
    caja.innerHTML = total
      ? `Mostrando las <strong>${total} imagen${total > 1 ? "es" : ""}</strong> del carrusel de Inicio y Tienda.`
      : "";
    return;
  }
  caja.innerHTML = `Mostrando el carrusel de <strong>${nombrePagina(filtro)}</strong>
    <button class="mini-btn" type="button" id="bannerVerTodasBtn">Ver todas</button>`;
}

const bannerEstadoEl = document.getElementById("bannerEstado");
if (bannerEstadoEl) {
  bannerEstadoEl.addEventListener("click", (event) => {
    if (event.target.id !== "bannerVerTodasBtn") return;
    const sel = document.getElementById("bannerVistaFilter");
    if (sel) sel.value = "";
    renderBanners();
  });
}

function renderBanners() {
  const filtroEl = document.getElementById("bannerVistaFilter");
  const filtro = filtroEl ? filtroEl.value : "";
  renderBannerHint(filtro);
  renderPortadas();
  const lista = filtro ? state.banners.filter((banner) => (banner.pagina || "home") === filtro) : state.banners;
  renderBannerEstado(filtro, lista.length);

  if (!lista.length) {
    document.getElementById("bannerRows").innerHTML = emptyRow(
      filtro === "nosotros" || filtro === "contactanos"
        ? nombrePagina(filtro) + " no usa carrusel: usa su tarjeta de arriba"
        : (filtro ? "No hay imagenes de " + nombrePagina(filtro) : "No hay imagenes en el carrusel")
    );
    return;
  }
  document.getElementById("bannerRows").innerHTML = lista.map((banner) => `
    <tr>
      <td>#${banner.idBanner}</td>
      <td class="pagina-cell"><strong>${nombrePagina(banner.pagina || "home")}</strong><small>${banner.pagina || "home"}</small></td>
      <td>${banner.titulo || "-"}</td>
      <td>${banner.subtitulo || "-"}</td>
      <td>${banner.orden || 0}</td>
      <td>${stateBadge(banner.activo === "SI" ? "ACTIVO" : "INACTIVO")}</td>
      <td>
        ${menuAcciones("img-" + banner.idBanner, `
          <button class="menu-item" onclick="editBanner(${banner.idBanner})">Editar</button>
          <button class="menu-item danger" onclick="deleteBanner(${banner.idBanner})">Eliminar</button>
        `)}
      </td>
    </tr>
  `).join("");
}

function editBanner(id) {
  const banner = state.banners.find((item) => item.idBanner === id);
  if (!banner) {
    toast("Imagen no encontrada");
    return;
  }

  const form = document.getElementById("bannerForm");
  form.idBanner.value = banner.idBanner;
  form.titulo.value = banner.titulo || "";
  form.subtitulo.value = banner.subtitulo || "";
  form.descripcion.value = banner.descripcion || "";
  form.imagenUrl.value = banner.imagenUrl || "";
  form.colorFondo.value = banner.colorFondo || "#1a1a2e";
  form.enlace.value = banner.enlace || "";
  form.orden.value = banner.orden || 0;
  form.pagina.value = banner.pagina || "home";
  form.activo.value = banner.activo || "SI";

  state.editingBannerId = banner.idBanner;

  const preview = document.getElementById("bannerImagePreview");
  if (preview) preview.innerHTML = banner.imagenUrl ? `<img src="${banner.imagenUrl}" alt="Imagen actual del banner" style="max-height:80px;border-radius:6px">` : "";

  const fileState = document.getElementById("bannerFileState");
  if (fileState) {
    if (banner.imagenUrl) {
      const corta = banner.imagenUrl.length > 34 ? banner.imagenUrl.slice(0, 34) + "…" : banner.imagenUrl;
      fileState.textContent = "Imagen actual: " + corta;
      fileState.title = banner.imagenUrl;
      fileState.classList.add("con-archivo");
    } else {
      fileState.textContent = "Ningun archivo seleccionado";
      fileState.title = "Ningun archivo seleccionado";
      fileState.classList.remove("con-archivo");
    }
  }

  form.classList.add("editando");
  document.getElementById("bannerFormTitle").textContent = `Editando imagen #${banner.idBanner}`;
  document.getElementById("bannerSubmitBtn").textContent = "Actualizar imagen";
  document.getElementById("cancelBannerEditBtn").classList.remove("hidden");
  document.getElementById("bannerForm").scrollIntoView({ behavior: "smooth", block: "start" });
}

function cancelBannerEdit() {
  state.editingBannerId = null;
  resetBannerForm();
}

function resetBannerForm() {
  const form = document.getElementById("bannerForm");
  form.reset();
  form.idBanner.value = "";
  form.classList.remove("editando");
  const preview = document.getElementById("bannerImagePreview");
  if (preview) preview.innerHTML = "";
  const fileState = document.getElementById("bannerFileState");
  if (fileState) {
    fileState.textContent = "Ningun archivo seleccionado";
    fileState.title = "Ningun archivo seleccionado";
    fileState.classList.remove("con-archivo");
  }
  document.getElementById("bannerFormTitle").textContent = "Nueva imagen";
  document.getElementById("bannerSubmitBtn").textContent = "Guardar imagen";
  document.getElementById("cancelBannerEditBtn").classList.add("hidden");
}

async function saveBanner(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const idBanner = form.get("idBanner");
  
  let imagenUrl = form.get("imagenUrl");
  const fileInput = document.getElementById("bannerImageFile");
  if (fileInput && fileInput.files.length > 0) {
    try {
      const uploadForm = new FormData();
      uploadForm.append("file", fileInput.files[0]);
      const uploadHeaders = {};
      if (authToken) {
        uploadHeaders.Authorization = `Bearer ${authToken}`;
      }
      const response = await fetch("/api/admin/upload", {
        method: "POST",
        headers: uploadHeaders,
        body: uploadForm
      });
      if (!response.ok) throw new Error("Error al subir imagen");
      const data = await response.json();
      imagenUrl = data.url;
    } catch (error) {
      toast("Error al subir la imagen");
      console.error(error);
      return;
    }
  }
  
  const banner = {
    titulo: form.get("titulo"),
    subtitulo: form.get("subtitulo"),
    descripcion: form.get("descripcion"),
    imagenUrl: imagenUrl,
    colorFondo: form.get("colorFondo") || null,
    enlace: form.get("enlace"),
    orden: Number(form.get("orden")),
    pagina: form.get("pagina"),
    activo: form.get("activo")
  };
  
  if (idBanner) {
    await saveAndRefresh(`/api/admin/banners/${idBanner}`, "PUT", banner, "Imagen actualizada");
    cancelBannerEdit();
    return;
  }
  await saveAndRefresh("/api/admin/banners", "POST", banner, "Imagen guardada");
  resetBannerForm();
}

async function deleteBanner(id) {
  await saveAndRefresh(`/api/admin/banners/${id}`, "DELETE", null, "Imagen eliminada");
}

/* Contenido */
function renderContenido() {
  const filtro = document.getElementById("contenidoVistaFilter").value;
  const busqueda = (document.getElementById("contenidoSearch") ? document.getElementById("contenidoSearch").value : "").trim().toLowerCase();
  let contenido = state.contenido;
  if (filtro) {
    contenido = contenido.filter((item) => item.vista === filtro);
  }

  if (state.filtroZona && (!filtro || filtro === state.filtroZona.vista)) {
    const zonasVista = MAPA_ZONAS[state.filtroZona.vista] || [];
    if (state.filtroZona.zona === "otros") {
      const listas = zonasVista.flatMap((z) => z.claves);
      contenido = contenido.filter((item) => item.vista === state.filtroZona.vista && !listas.includes(item.clave));
    } else {
      const def = zonasVista.find((z) => z.id === state.filtroZona.zona);
      if (def) {
        contenido = contenido.filter((item) => item.vista === state.filtroZona.vista && def.claves.includes(item.clave));
      }
    }
  }

  if (busqueda) {
    contenido = contenido.filter((item) =>
      (item.clave || "").toLowerCase().includes(busqueda) ||
      etiquetaClave(item.clave).toLowerCase().includes(busqueda) ||
      (item.valorTexto || "").toLowerCase().includes(busqueda)
    );
  }

  if (!contenido.length) {
    const hayFiltro = filtro || busqueda || state.filtroZona;
    document.getElementById("contenidoRows").innerHTML = emptyRow(hayFiltro ? "Sin resultados para este filtro" : "No hay contenido registrado");
    return;
  }

  const nombresVistas = {
    home: "Inicio (inicio.html)",
    tienda: "Tienda (tienda.html)",
    login: "Login (index.html)",
    productos: "Productos (productos.html)",
    nosotros: "Nosotros (nosotros.html)",
    contactanos: "Contacto (contactanos.html)",
    footer: "Footer (todas las paginas)"
  };

  document.getElementById("contenidoRows").innerHTML = contenido.map((item) => `
    <tr class="${state.editingContenidoId === item.idContenido ? "fila-editando" : ""}">
      <td>#${item.idContenido}</td>
      <td>${nombresVistas[item.vista] || item.vista}</td>
      <td><strong>${etiquetaClave(item.clave)}</strong><br><small style="color:#94a3b8;">${item.clave}</small></td>
      <td>${(item.valorTexto || (item.imagenUrl ? item.imagenUrl : "-")).substring(0, 50)}${(item.valorTexto || "").length > 50 ? "..." : ""}</td>
      <td>${stateBadge(item.activo === "SI" ? "ACTIVO" : "INACTIVO")}</td>
      <td>
        ${menuAcciones("cnt-" + item.idContenido, `
          <button class="menu-item" onclick="editContenido(${item.idContenido})">Editar</button>
          <button class="menu-item danger" onclick="deleteContenido(${item.idContenido})">Eliminar</button>
        `)}
      </td>
    </tr>
  `).join("");
}

/* Mapa interactivo 2D de la pagina COMPLETA (en el orden real del sitio) */
function renderMapa() {
  const chips = document.getElementById("mapaChips");
  const plano = document.getElementById("mapaZonas");
  if (!chips || !plano) return;

  const filtro = document.getElementById("contenidoVistaFilter").value;
  const vista = filtro || "home";

  chips.innerHTML = MAPA_PAGINAS.map((p) =>
    `<button class="mapa-chip${p.id === vista ? " activo" : ""}" data-vista="${p.id}">${p.nombre}</button>`
  ).join("") + `<button class="mapa-chip${!filtro ? " activo" : ""}" data-vista="">Ver todo</button>`;

  const zonas = MAPA_ZONAS[vista] || [];
  const items = state.contenido.filter((c) => c.vista === vista);
  const usadas = zonas.filter((z) => z.claves && z.claves.length).flatMap((z) => z.claves);
  const otros = items.filter((c) => !usadas.includes(c.clave));
  const bannersPag = state.banners.filter((b) => (b.pagina || "home") === vista && b.activo === "SI");

  let i = 0;
  const destacada = (z) => state.filtroZona && state.filtroZona.vista === vista && state.filtroZona.zona === z.id;

  /* Bloque BANNER: miniatura real (imagen o color) + cuantos hay activos */
  const bloqueBanner = (z) => {
    const n = bannersPag.length;
    const heroItem = items.find((c) => c.clave === "imagen_fondo");
    const img = n ? (bannersPag[0].imagenUrl || "") : ((heroItem && (heroItem.valorTexto || heroItem.imagenUrl)) || "");
    const color = n ? (bannersPag[0].colorFondo || "") : "";
    let sub;
    if (n) {
      sub = `${n} activo${n > 1 ? "s" : ""} · se edita en Portadas`;
    } else if (heroItem) {
      sub = "Sin banner en Banners · la imagen sale de Contenido";
    } else {
      sub = "Aun no hay banner para esta pagina";
    }
    const fondo = img ? `background-image:url('${img}')` : `background-color:${color || "#1a1a2e"}`;
    const cuenta = n || (z.claves ? items.filter((c) => z.claves.includes(c.clave)).length : 0);
    return `<button class="mapa-bloque mapa-banner${destacada(z) ? " activa" : ""}" style="--i:${i++}" data-accion="banner" data-vista="${vista}" data-zona="${z.id}">
        <span class="mapa-banner-media" style="${fondo}"><span class="mapa-banner-tag">BANNER</span></span>
        <span class="mapa-bloque-txt"><strong>${z.nombre}</strong><small>${sub}</small></span>
        <span class="mapa-cont">${cuenta}</span>
      </button>`;
  };

  /* Bloque FIJO: sin textos editables (pero dice donde se gestiona) */
  const bloqueVisual = (z) => {
    const tag = z.ir ? z.donde : "fijo";
    return `<button class="mapa-bloque mapa-visual" style="--i:${i++}" data-accion="visual" data-vista="${vista}" data-zona="${z.id}" data-ir="${z.ir || ""}" data-donde="${z.donde || ""}">
        <span class="mapa-ico">${z.icono || "◻️"}</span>
        <span class="mapa-bloque-txt"><strong>${z.nombre}</strong><small>${z.desc || "Zona sin textos editables"}</small></span>
        <span class="mapa-tag">${tag}</span>
      </button>`;
  };

  /* Bloque PIE: su contenido vive en la vista footer */
  const bloquePie = (z) => {
    const n = state.contenido.filter((c) => c.vista === "footer" && CLAVES_FOOTER.includes(c.clave)).length;
    return `<button class="mapa-bloque mapa-pie" style="--i:${i++}" data-accion="pie" data-vista="${vista}" data-zona="${z.id}">
        <span class="mapa-ico">${z.icono || "📎"}</span>
        <span class="mapa-bloque-txt"><strong>${z.nombre}</strong><small>${z.desc}</small></span>
        <span class="mapa-cont">${n}</span>
      </button>`;
  };

  /* Bloque editable: filtra la tabla a esa zona */
  const bloqueEditable = (z) => {
    const n = items.filter((c) => z.claves.includes(c.clave)).length;
    const hero = z.id === "portada" || z.id === "banner";
    return `<button class="mapa-bloque${hero ? " hero" : ""}${destacada(z) ? " activa" : ""}" style="--i:${i++}" data-accion="zona" data-vista="${vista}" data-zona="${z.id}">
        <span class="mapa-ico">${z.icono || "✏️"}</span>
        <span class="mapa-bloque-txt"><strong>${z.nombre}</strong><small>${z.desc || "Textos de esta zona"}</small></span>
        <span class="mapa-cont">${n}</span>
      </button>`;
  };

  let html = "";
  zonas.forEach((z) => {
    if (z.tipo === "banner") html += bloqueBanner(z);
    else if (z.tipo === "visual") html += bloqueVisual(z);
    else if (z.tipo === "pie") html += bloquePie(z);
    else html += bloqueEditable(z);
  });

  if (otros.length) {
    const activaOtros = state.filtroZona && state.filtroZona.vista === vista && state.filtroZona.zona === "otros";
    html += `<button class="mapa-bloque${activaOtros ? " activa" : ""}" style="--i:${i++}" data-accion="zona" data-vista="${vista}" data-zona="otros">
        <span class="mapa-ico">🧩</span>
        <span class="mapa-bloque-txt"><strong>Otros (sin clasificar)</strong><small>Textos que no encajan en ninguna zona</small></span>
        <span class="mapa-cont">${otros.length}</span>
      </button>`;
  }

  plano.innerHTML = html || `<div class="mapa-strip">Esta pagina no tiene zonas definidas</div>`;
}

/* Sincronizacion: ilumina en el mapa la zona del campo que se esta editando */
function resaltarZona(vista, clave) {
  document.querySelectorAll(".mapa-bloque.resaltada").forEach((b) => b.classList.remove("resaltada"));
  if (!vista || !clave) return;
  const zonas = MAPA_ZONAS[vista] || [];
  if (!zonas.length) return;
  const def = zonas.find((z) => z.claves && z.claves.includes(clave));

  /* Si el mapa esta mostrando otra pagina, lo movemos a la del texto editado */
  const select = document.getElementById("contenidoVistaFilter");
  if (select && select.value !== vista) {
    select.value = vista;
    state.filtroZona = null;
    renderContenido();
    renderMapa();
  }

  const id = def ? def.id : "otros";
  const bloque = document.querySelector(`.mapa-bloque[data-zona="${id}"]`);
  if (bloque) {
    bloque.classList.add("resaltada");
    bloque.scrollIntoView({ behavior: "smooth", block: "nearest" });
  }
}

/* El formulario de Contenido vive en la seccion Contenido, pero mientras
   se edita se "flota" (position: fixed) y puede viajar a la seccion
   Banners para editar las portadas fijas de Nosotros/Contacto. */
const contenidoFormHome = { parent: null, next: null };

function guardarCasaFormContenido() {
  const form = document.getElementById("contenidoForm");
  if (form && !contenidoFormHome.parent) {
    contenidoFormHome.parent = form.parentElement;
    contenidoFormHome.next = form.nextElementSibling;
  }
}

function devolverFormContenido() {
  const form = document.getElementById("contenidoForm");
  if (!contenidoFormHome.parent || !form) return;
  if (form.parentElement === contenidoFormHome.parent) return;
  const ref = contenidoFormHome.next;
  if (ref && ref.parentElement === contenidoFormHome.parent) {
    contenidoFormHome.parent.insertBefore(form, ref);
  } else {
    contenidoFormHome.parent.appendChild(form);
  }
}

function moverFormContenidoA(destino) {
  guardarCasaFormContenido();
  const form = document.getElementById("contenidoForm");
  if (form && destino && form.parentElement !== destino) {
    destino.appendChild(form);
  }
}

/* La tabla ocupa todo el ancho cuando el formulario esta oculto o flotando */
function syncContenidoGrid() {
  const form = document.getElementById("contenidoForm");
  const grid = document.getElementById("contenidoGrid");
  if (!form || !grid) return;
  const visible = !form.classList.contains("hidden") && !form.classList.contains("flotante");
  grid.classList.toggle("solo-tabla", !visible);
}

function editContenido(id) {
  const contenido = state.contenido.find((item) => item.idContenido === id);
  if (!contenido) {
    toast("Contenido no encontrado");
    return;
  }

  const form = document.getElementById("contenidoForm");
  devolverFormContenido();
  form.classList.remove("hidden");
  form.classList.add("flotante");
  form.idContenido.value = contenido.idContenido;
  form.vista.value = contenido.vista || "";
  form.clave.value = contenido.clave || "";
  form.valorTexto.value = contenido.valorTexto || "";
  form.imagenUrl.value = contenido.imagenUrl || "";
  form.activo.value = contenido.activo || "SI";

  const meta = document.getElementById("contenidoEditMeta");
  if (meta) {
    meta.classList.remove("hidden");
    meta.innerHTML = `
      <span><b>Campo:</b> ${etiquetaClave(contenido.clave)}</span>
      <span><b>Pagina:</b> ${nombrePagina(contenido.vista)}</span>
      <span><b>ID:</b> #${contenido.idContenido}</span>
      <span><b>Clave:</b> ${contenido.clave}</span>`;
  }

  state.editingContenidoId = contenido.idContenido;
  resaltarZona(contenido.vista, contenido.clave);
  document.getElementById("contenidoFormTitle").textContent = `Editando: ${etiquetaClave(contenido.clave)}`;
  document.getElementById("contenidoSubmitBtn").textContent = "Guardar cambios";
  document.getElementById("cancelContenidoEditBtn").classList.remove("hidden");
  syncContenidoGrid();
  renderContenido();
}

function cancelContenidoEdit() {
  state.editingContenidoId = null;
  resetContenidoForm();
  resaltarZona("", "");
  renderContenido();
}

function resetContenidoForm() {
  const form = document.getElementById("contenidoForm");
  form.reset();
  form.idContenido.value = "";
  form.classList.remove("flotante");
  form.classList.add("hidden");
  devolverFormContenido();
  const meta = document.getElementById("contenidoEditMeta");
  if (meta) {
    meta.classList.add("hidden");
    meta.innerHTML = "";
  }
  document.getElementById("contenidoFormTitle").textContent = "Nuevo contenido";
  document.getElementById("contenidoSubmitBtn").textContent = "Guardar contenido";
  document.getElementById("cancelContenidoEditBtn").classList.add("hidden");
  syncContenidoGrid();
}

async function saveContenido(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const idContenido = form.get("idContenido");

  let valorTexto = form.get("valorTexto");
  let imagenUrl = form.get("imagenUrl");
  const fileInput = document.getElementById("contenidoImageFile");
  if (fileInput && fileInput.files.length > 0) {
    try {
      const uploadForm = new FormData();
      uploadForm.append("file", fileInput.files[0]);
      const uploadHeaders = {};
      if (authToken) uploadHeaders.Authorization = `Bearer ${authToken}`;
      const response = await fetch("/api/admin/upload", {
        method: "POST",
        headers: uploadHeaders,
        body: uploadForm
      });
      if (!response.ok) throw new Error("Error al subir imagen");
      const data = await response.json();
      if (!data.url) throw new Error("El servidor no devolvio la URL");
      imagenUrl = data.url;
      valorTexto = data.url;
      toast("Imagen subida a Cloudinary");
    } catch (error) {
      toast("Error al subir la imagen");
      console.error(error);
      return;
    }
  }

  const contenido = {
    vista: form.get("vista"),
    clave: form.get("clave"),
    valorTexto: valorTexto,
    imagenUrl: imagenUrl,
    activo: form.get("activo")
  };
  
  if (idContenido) {
    const existente = state.contenido.find((item) => String(item.idContenido) === String(idContenido));
    const nombre = existente ? etiquetaClave(existente.clave) : "este contenido";
    const pagina = existente ? nombrePagina(existente.vista) : "";
    const seguro = window.confirm(`¿Guardar los cambios de «${nombre}»${pagina ? " (" + pagina + ")" : ""}?`);
    if (!seguro) {
      toast("Edicion cancelada: no se guardo nada");
      return;
    }
    await saveAndRefresh(`/api/admin/contenido/${idContenido}`, "PUT", contenido, "Contenido actualizado");
    cancelContenidoEdit();
    return;
  }
  await saveAndRefresh("/api/admin/contenido", "POST", contenido, "Contenido guardado");
  resetContenidoForm();
  const formNuevo = document.getElementById("contenidoForm");
  formNuevo.classList.remove("hidden");
  syncContenidoGrid();
}

async function deleteContenido(id) {
  await saveAndRefresh(`/api/admin/contenido/${id}`, "DELETE", null, "Contenido eliminado");
}

/* Promociones */
function renderPromociones() {
  const rows = document.getElementById("promoRows");
  if (!rows) return;
  if (!state.promociones.length) {
    rows.innerHTML = emptyRow("No hay promociones registradas");
    return;
  }

  rows.innerHTML = state.promociones.map((promo) => {
    const objetivo = promo.tipo === "PRODUCTO"
      ? state.productos.find((p) => p.idProducto === promo.idReferencia)
      : state.categorias.find((c) => c.idCategoria === promo.idReferencia);
    const nombreObjetivo = objetivo
      ? (promo.tipo === "PRODUCTO" ? objetivo.nombre : `Categoria: ${objetivo.nombre}`)
      : `#${promo.idReferencia}`;
    const vigencia = [promo.fechaInicio, promo.fechaFin]
      .map((f) => (f ? dateFormat.format(new Date(f)) : "..."))
      .join(" - ");
    return `
    <tr>
      <td>#${promo.idPromocion}</td>
      <td>${promo.tipo === "PRODUCTO" ? "Producto" : "Categoria"}</td>
      <td>${nombreObjetivo}</td>
      <td>${promo.nombre || "-"}</td>
      <td><span class="badge danger">-${promo.porcentaje}%</span></td>
      <td>${vigencia}</td>
      <td>${stateBadge(promo.estado)}</td>
      <td>
        ${menuAcciones("pro-" + promo.idPromocion, `
          <button class="menu-item" onclick="editPromo(${promo.idPromocion})">Editar</button>
          <button class="menu-item danger" onclick="deletePromo(${promo.idPromocion})">Eliminar</button>
        `)}
      </td>
    </tr>
  `;
  }).join("");
}

function renderPromoReferencias() {
  const select = document.getElementById("promoReferencia");
  if (!select) return;
  const tipo = document.getElementById("promoTipo").value;
  const items = tipo === "PRODUCTO" ? state.productos : state.categorias;
  const valueKey = tipo === "PRODUCTO" ? "idProducto" : "idCategoria";
  select.innerHTML = items.map((item) => `<option value="${item[valueKey]}">${item.nombre}</option>`).join("");
}

function editPromo(id) {
  const promo = state.promociones.find((item) => item.idPromocion === id);
  if (!promo) {
    toast("Promocion no encontrada");
    return;
  }

  const form = document.getElementById("promoForm");
  form.idPromocion.value = promo.idPromocion;
  form.tipo.value = promo.tipo || "PRODUCTO";
  renderPromoReferencias();
  form.idReferencia.value = promo.idReferencia;
  form.nombre.value = promo.nombre || "";
  form.porcentaje.value = promo.porcentaje;
  form.mensaje.value = promo.mensaje || "";
  form.fechaInicio.value = promo.fechaInicio ? promo.fechaInicio.substring(0, 16) : "";
  form.fechaFin.value = promo.fechaFin ? promo.fechaFin.substring(0, 16) : "";
  form.estado.value = promo.estado || "ACTIVO";

  state.editingPromoId = promo.idPromocion;
  document.getElementById("promoFormTitle").textContent = `Editando promocion #${promo.idPromocion}`;
  document.getElementById("promoSubmitBtn").textContent = "Actualizar promocion";
  document.getElementById("cancelPromoEditBtn").classList.remove("hidden");
  abrirPromoForm();
}

function cancelPromoEdit() {
  state.editingPromoId = null;
  resetPromoForm();
  cerrarPromoForm();
}

function resetPromoForm() {
  const form = document.getElementById("promoForm");
  form.reset();
  form.idPromocion.value = "";
  renderPromoReferencias();
  document.getElementById("promoFormTitle").textContent = "Nueva promocion";
  document.getElementById("promoSubmitBtn").textContent = "Guardar promocion";
  document.getElementById("cancelPromoEditBtn").classList.add("hidden");
}

async function savePromo(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const idPromocion = form.get("idPromocion");
  const promocion = {
    tipo: form.get("tipo"),
    idReferencia: Number(form.get("idReferencia")),
    nombre: form.get("nombre"),
    mensaje: form.get("mensaje"),
    porcentaje: Number(form.get("porcentaje")),
    fechaInicio: form.get("fechaInicio") || null,
    fechaFin: form.get("fechaFin") || null,
    estado: form.get("estado")
  };

  if (idPromocion) {
    await saveAndRefresh(`/api/admin/promociones/${idPromocion}`, "PUT", promocion, "Promocion actualizada");
    cancelPromoEdit();
    return;
  }
  await saveAndRefresh("/api/admin/promociones", "POST", promocion, "Promocion guardada");
  resetPromoForm();
  cerrarPromoForm();
}

async function deletePromo(id) {
  await saveAndRefresh(`/api/admin/promociones/${id}`, "DELETE", null, "Promocion eliminada");
}

loadData();
