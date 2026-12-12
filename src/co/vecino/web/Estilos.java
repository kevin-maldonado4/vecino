package co.vecino.web;

/**
 * Hoja de estilos y script del navegador. Se sirven desde /estatico/ y van incluidos en el código
 * para que la aplicación funcione sin archivos externos ni conexión a internet.
 * Paleta tomada de los prototipos en Figma: verde Vecino + botón principal naranja,
 * corrigiendo los problemas de contraste señalados en la revisión.
 */
final class Estilos {
    private Estilos() {
    }

    static final String CSS = """
:root{
  --verde-900:#0f3324;--verde-800:#164a34;--verde-700:#1f6f4a;--verde-600:#26875a;--verde-100:#e3f2ea;--verde-50:#f1f8f4;
  --naranja:#e8701a;--naranja-osc:#c95c0c;--naranja-100:#fdeedf;
  --ambar:#9a6100;--ambar-100:#fff3d6;--rojo:#b42318;--rojo-100:#fde8e6;--azul:#1d5fae;--azul-100:#e4efff;
  --texto:#1d2420;--texto-2:#4a544e;--borde:#dfe5e1;--fondo:#f7f6f2;--blanco:#fff;
  --radio:14px;--sombra:0 1px 2px rgba(16,40,28,.06),0 4px 16px rgba(16,40,28,.06);
  --fuente:"Segoe UI",system-ui,-apple-system,Roboto,"Helvetica Neue",Arial,sans-serif;
}
*{box-sizing:border-box}
html{-webkit-text-size-adjust:100%}
body{margin:0;font-family:var(--fuente);color:var(--texto);background:var(--fondo);line-height:1.5;font-size:16px;min-height:100vh;display:flex;flex-direction:column}
body > main.contenedor{flex:1 0 auto;width:100%}
body > .panel{flex:1 0 auto}
img{max-width:100%;display:block}
a{color:var(--verde-700)}
h1,h2,h3,h4{line-height:1.2;margin:0 0 .5em}
h1{font-size:clamp(1.6rem,3vw,2.2rem)}
h2{font-size:1.35rem}
h3{font-size:1.05rem}
p{margin:0 0 1em}
.tenue{color:var(--texto-2)}
.saltar{position:absolute;left:-999px;top:0;background:var(--verde-900);color:#fff;padding:8px 12px;z-index:100}
.saltar:focus{left:8px}
:focus-visible{outline:3px solid #f6b26b;outline-offset:2px}
.contenedor{max-width:1180px;margin:0 auto;padding:24px 16px 48px}

/* ---------- barra superior ---------- */
.barra{background:var(--blanco);border-bottom:1px solid var(--borde);position:sticky;top:0;z-index:20}
.barra-interior{max-width:1180px;margin:0 auto;padding:10px 16px;display:flex;align-items:center;gap:20px;flex-wrap:wrap}
.marca{display:flex;align-items:center;gap:10px;text-decoration:none;color:var(--texto)}
.marca-logo{width:38px;height:38px;border-radius:11px;background:var(--verde-700);color:#fff;display:grid;place-items:center;font-weight:800;font-size:20px}
.marca-texto{display:flex;flex-direction:column;line-height:1.1}
.marca-texto strong{font-size:1.15rem}
.marca-texto small{color:var(--verde-700);font-weight:600;font-size:.75rem;letter-spacing:.02em}
.nav-principal{display:flex;gap:4px;flex-wrap:wrap}
.nav-principal a,.nav-enlace{color:var(--texto);text-decoration:none;padding:8px 12px;border-radius:10px;font-weight:500}
.nav-principal a:hover,.nav-enlace:hover{background:var(--verde-50);color:var(--verde-700)}
.nav-usuario{margin-left:auto;display:flex;align-items:center;gap:8px;flex-wrap:wrap}
.nav-usuario form{margin:0}
.nav-carrito{position:relative;display:flex;align-items:center;gap:6px;text-decoration:none;color:var(--texto);padding:8px 12px;border-radius:10px;font-weight:500}
.nav-carrito:hover{background:var(--verde-50)}
.contador{background:var(--naranja);color:#fff;border-radius:999px;font-size:.75rem;font-weight:700;min-width:20px;height:20px;display:inline-grid;place-items:center;padding:0 6px}
.saludo{display:flex;align-items:center;gap:8px;padding:4px 8px}
.saludo-texto{display:flex;flex-direction:column;line-height:1.1;font-weight:600;font-size:.9rem}
.saludo-texto small{font-weight:500;color:var(--texto-2);font-size:.75rem}
.avatar{width:32px;height:32px;border-radius:50%;background:var(--verde-100);color:var(--verde-800);display:grid;place-items:center;font-weight:700}

/* ---------- botones ---------- */
.btn{display:inline-flex;align-items:center;justify-content:center;gap:8px;border:1px solid transparent;border-radius:10px;padding:10px 18px;font:inherit;font-weight:600;cursor:pointer;text-decoration:none;line-height:1.2;transition:background .15s,border-color .15s}
.btn-primario{background:var(--naranja);color:#fff}
.btn-primario:hover{background:var(--naranja-osc)}
.btn-secundario{background:var(--blanco);color:var(--verde-800);border-color:var(--borde)}
.btn-secundario:hover{border-color:var(--verde-600);background:var(--verde-50)}
.btn-verde{background:var(--verde-700);color:#fff}
.btn-verde:hover{background:var(--verde-800)}
.btn-peligro{background:var(--blanco);color:var(--rojo);border-color:#f1c4bf}
.btn-peligro:hover{background:var(--rojo-100)}
.btn-texto{background:transparent;color:var(--texto);padding:8px 12px}
.btn-texto:hover{background:var(--verde-50)}
.btn-pequeno{padding:6px 12px;font-size:.875rem;border-radius:8px}
.btn-bloque{width:100%}
.acciones{display:flex;gap:8px;flex-wrap:wrap;align-items:center}
.acciones form{margin:0}

/* ---------- alertas e insignias ---------- */
.alerta{padding:12px 16px;border-radius:12px;margin:0 0 20px;font-weight:500;border:1px solid}
.alerta-exito{background:var(--verde-100);color:var(--verde-900);border-color:#bfe0cd}
.alerta-error{background:var(--rojo-100);color:#7a1a12;border-color:#f3c3be}
.alerta-info{background:var(--azul-100);color:#123c70;border-color:#c5dafa}
.insignia{display:inline-flex;align-items:center;gap:4px;padding:3px 10px;border-radius:999px;font-size:.78rem;font-weight:700;white-space:nowrap}
.insignia-verde{background:var(--verde-100);color:var(--verde-800)}
.insignia-ambar{background:var(--ambar-100);color:var(--ambar)}
.insignia-rojo{background:var(--rojo-100);color:var(--rojo)}
.insignia-azul{background:var(--azul-100);color:var(--azul)}
.insignia-gris{background:#eef0ef;color:#4a524d}
.insignia-naranja{background:var(--naranja-100);color:#a84a06}

/* ---------- tarjetas ---------- */
.tarjeta{background:var(--blanco);border:1px solid var(--borde);border-radius:var(--radio);padding:24px;box-shadow:var(--sombra)}
.tarjeta + .tarjeta{margin-top:20px}
.tarjeta-titulo{display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;margin-bottom:16px}
.tarjeta-titulo h2{margin:0}
.seccion{margin:40px 0}
.seccion-titulo{display:flex;justify-content:space-between;align-items:end;gap:12px;margin-bottom:16px;flex-wrap:wrap}
.seccion-titulo h2{margin:0}

/* ---------- portada ---------- */
.hero{display:grid;grid-template-columns:1.4fr 1fr;gap:28px;align-items:center;background:linear-gradient(135deg,var(--verde-800),var(--verde-700));color:#fff;border-radius:22px;padding:40px;margin-top:8px}
.hero h1{font-size:clamp(1.7rem,3.4vw,2.6rem)}
.hero p{color:#dcefe4;font-size:1.08rem}
.etiqueta-hero{display:inline-block;background:rgba(255,255,255,.14);color:#fff;border-radius:999px;padding:4px 12px;font-weight:600;font-size:.85rem;margin-bottom:14px}
.buscador{display:flex;gap:8px;background:#fff;padding:6px;border-radius:14px;max-width:620px}
.buscador input{flex:1;border:0;padding:10px 12px;font:inherit;border-radius:10px;min-width:0;color:var(--texto)}
.buscador input:focus{outline:none}
.hero-datos{display:grid;grid-template-columns:1fr 1fr;gap:12px}
.hero-dato{background:rgba(255,255,255,.1);border:1px solid rgba(255,255,255,.18);border-radius:16px;padding:18px}
.hero-dato strong{display:block;font-size:1.9rem}
.hero-dato span{color:#dcefe4;font-size:.9rem}
.categorias{display:flex;gap:10px;flex-wrap:wrap}
.chip-cat{display:flex;align-items:center;gap:8px;background:var(--blanco);border:1px solid var(--borde);border-radius:999px;padding:8px 16px;text-decoration:none;color:var(--texto);font-weight:500}
.chip-cat:hover,.chip-cat.activo{border-color:var(--verde-600);background:var(--verde-50);color:var(--verde-800)}
.cta{display:flex;justify-content:space-between;align-items:center;gap:20px;flex-wrap:wrap;background:var(--naranja-100);border:1px solid #f7d3b3;border-radius:20px;padding:28px}
.cta h2{margin:0 0 4px}

/* ---------- productos y negocios ---------- */
.rejilla{display:grid;grid-template-columns:repeat(auto-fill,minmax(220px,1fr));gap:18px}
.tarjeta-producto{background:var(--blanco);border:1px solid var(--borde);border-radius:var(--radio);overflow:hidden;text-decoration:none;color:var(--texto);display:flex;flex-direction:column;transition:transform .15s,box-shadow .15s}
.tarjeta-producto:hover{transform:translateY(-2px);box-shadow:var(--sombra)}
.tp-imagen{position:relative;aspect-ratio:4/3;overflow:hidden}
.tp-img{width:100%;height:100%;object-fit:cover}
.tp-descuento{position:absolute;top:10px;left:10px;background:var(--naranja);color:#fff;font-weight:800;border-radius:8px;padding:3px 8px;font-size:.85rem}
.tp-cuerpo{padding:14px 16px 16px}
.tp-cuerpo h3{margin:4px 0 8px}
.tp-negocio{font-size:.8rem;color:var(--texto-2)}
.precio{display:flex;align-items:baseline;gap:8px;flex-wrap:wrap}
.precio-final{font-weight:800;font-size:1.15rem;color:var(--verde-900)}
.precio-antes{color:var(--texto-2);font-size:.9rem}
.mosaico{display:grid;place-items:center;width:100%;height:100%}
.mosaico span{font-size:3rem;filter:drop-shadow(0 2px 4px rgba(0,0,0,.12))}
.mosaico-comida{background:linear-gradient(135deg,#ffe2c4,#ffc999)}
.mosaico-arte{background:linear-gradient(135deg,#fde1d3,#f4b9a0)}
.mosaico-animales{background:linear-gradient(135deg,#e2f1d9,#bfe0a8)}
.mosaico-moda{background:linear-gradient(135deg,#efe1f7,#d7bdec)}
.mosaico-hogar{background:linear-gradient(135deg,#dff1ea,#b1dcc9)}
.mosaico-belleza{background:linear-gradient(135deg,#fde3ee,#f6bcd5)}
.mosaico-tecnologia{background:linear-gradient(135deg,#dde9fb,#b4ccf3)}
.mosaico-servicios{background:linear-gradient(135deg,#e9ecef,#cfd6dc)}
.mosaico-otros{background:linear-gradient(135deg,#f2efe6,#ddd5bf)}
.tarjeta-negocio{display:flex;gap:16px;background:var(--blanco);border:1px solid var(--borde);border-radius:var(--radio);padding:16px;text-decoration:none;color:var(--texto);transition:box-shadow .15s}
.tarjeta-negocio:hover{box-shadow:var(--sombra)}
.tarjeta-negocio h3{margin:0 0 2px}
.tarjeta-negocio p{margin:0 0 4px;font-size:.9rem}
.tn-logo{width:72px;height:72px;min-width:72px;border-radius:16px}
.tn-logo span{font-size:2rem}
.tn-desc{color:var(--texto)}
.tn-meta{font-size:.8rem;color:var(--verde-700);font-weight:600}
.rejilla-negocios{display:grid;grid-template-columns:repeat(auto-fill,minmax(300px,1fr));gap:16px}

/* ---------- búsqueda ---------- */
.busqueda{display:grid;grid-template-columns:260px 1fr;gap:24px;align-items:start}
.filtros{position:sticky;top:84px}
.filtros h2{font-size:1.05rem}
.check{display:flex;gap:8px;align-items:center;margin:8px 0 16px;font-weight:500}
.check input{width:18px;height:18px;accent-color:var(--verde-700)}
.resultados-cabecera{display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;margin-bottom:16px}
.buscador-grande{display:flex;gap:8px;margin-bottom:20px}
.buscador-grande input{flex:1;min-width:0}
.vacio{text-align:center;padding:48px 16px;max-width:560px;margin:0 auto}
.vacio-icono{font-size:3rem;margin-bottom:8px}
.vacio p{color:var(--texto-2)}

/* ---------- detalle de producto ---------- */
.detalle{display:grid;grid-template-columns:1fr 1fr;gap:36px;align-items:start}
.detalle-imagen{border-radius:20px;overflow:hidden;aspect-ratio:1/1;border:1px solid var(--borde)}
.detalle-imagen .det-img{width:100%;height:100%;object-fit:cover}
.detalle-imagen .mosaico span{font-size:7rem}
.detalle .precio-final{font-size:2rem}
.detalle-negocio{display:flex;align-items:center;gap:12px;padding:12px;border:1px solid var(--borde);border-radius:12px;text-decoration:none;color:var(--texto);background:var(--blanco);margin:16px 0}
.detalle-negocio .tn-logo{width:48px;height:48px;min-width:48px;border-radius:12px}
.detalle-negocio .tn-logo span{font-size:1.4rem}
.comprar{display:flex;gap:10px;align-items:end;flex-wrap:wrap;margin-top:16px}
.comprar .campo{margin:0;width:110px}
.miga{font-size:.9rem;margin-bottom:16px;color:var(--texto-2)}
.miga a{color:var(--texto-2)}

/* ---------- formularios ---------- */
.campo{margin-bottom:16px}
.campo label{display:block;font-weight:600;font-size:.9rem;margin-bottom:6px}
input[type=text],input[type=email],input[type=password],input[type=number],input[type=search],input[type=tel],input[type=url],input[type=date],select,textarea{width:100%;font:inherit;color:var(--texto);background:#fff;border:1px solid #c9d2cc;border-radius:10px;padding:10px 12px}
input:focus,select:focus,textarea:focus{outline:none;border-color:var(--verde-600);box-shadow:0 0 0 3px rgba(38,135,90,.18)}
input::placeholder,textarea::placeholder{color:#6b756f}
.con-error input,.con-error select,.con-error textarea{border-color:var(--rojo);background:#fffafa}
.error-campo{color:var(--rojo);font-size:.85rem;margin:6px 0 0;font-weight:500}
.ayuda{font-size:.85rem;color:var(--texto-2);margin:6px 0 0}
.clave{position:relative}
.clave input{padding-right:46px}
.ojo{position:absolute;right:6px;top:50%;transform:translateY(-50%);background:transparent;border:0;color:var(--texto-2);cursor:pointer;padding:6px;border-radius:8px;display:grid}
.ojo:hover,.ojo.activo{color:var(--verde-700);background:var(--verde-50)}
.fila{display:grid;grid-template-columns:1fr 1fr;gap:16px}
.fila-3{display:grid;grid-template-columns:repeat(3,1fr);gap:16px}
fieldset{border:1px solid var(--borde);border-radius:var(--radio);padding:18px;margin:0 0 18px}
legend{font-weight:700;padding:0 6px}

/* ---------- acceso (login / registro) ---------- */
.simple{min-height:100vh;display:grid;place-items:center;padding:24px 16px}
.acceso{display:grid;grid-template-columns:minmax(260px,420px) minmax(300px,560px);background:var(--blanco);border-radius:24px;overflow:hidden;box-shadow:0 10px 40px rgba(16,40,28,.12);width:100%;max-width:980px}
.acceso-marca{background:linear-gradient(160deg,var(--verde-900),var(--verde-700));color:#fff;padding:36px;display:flex;flex-direction:column;gap:20px}
.acceso-marca .marca{color:#fff}
.acceso-marca .marca-logo{background:#fff;color:var(--verde-800)}
.acceso-marca .marca-texto small{color:#bfe6cf}
.acceso-marca h2{font-size:1.6rem;margin-top:auto}
.acceso-marca p{color:#dcefe4;font-size:1rem}
.prueba-social{display:flex;align-items:center;gap:10px;background:rgba(255,255,255,.1);border-radius:12px;padding:12px;font-size:.92rem;color:#eef8f2}
.prueba-social strong{color:#fff}
.acceso-form{padding:36px}
.pestanas{display:flex;background:var(--fondo);border-radius:12px;padding:4px;margin-bottom:22px}
.pestanas a{flex:1;text-align:center;padding:10px;border-radius:9px;text-decoration:none;color:var(--texto-2);font-weight:600}
.pestanas a.activo{background:var(--blanco);color:var(--texto);box-shadow:var(--sombra)}
.roles{display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-bottom:18px}
.rol{position:relative}
.rol input{position:absolute;opacity:0;inset:0}
.rol label{display:block;border:2px solid var(--borde);border-radius:12px;padding:14px;cursor:pointer;height:100%}
.rol label strong{display:block}
.rol label span{font-size:.85rem;color:var(--texto-2)}
.rol input:checked + label{border-color:var(--verde-600);background:var(--verde-50)}
.rol input:focus-visible + label{outline:3px solid #f6b26b;outline-offset:2px}
.solo-emprendedor{display:none}
.es-emprendedor .solo-emprendedor{display:block}
.enlaces-acceso{display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;margin:-4px 0 18px;font-size:.92rem}
.legal{font-size:.82rem;color:var(--texto-2);text-align:center;margin-top:14px}
.demo{margin-top:20px;background:var(--fondo);border-radius:12px;padding:14px;font-size:.85rem}
.demo summary{cursor:pointer;font-weight:600}
.demo table{width:100%;margin-top:8px;border-collapse:collapse}
.demo td{padding:4px 6px;border-top:1px solid var(--borde)}
.demo code{font-size:.82rem}

/* ---------- panel con menú lateral ---------- */
.panel{display:grid;grid-template-columns:240px 1fr;min-height:calc(100vh - 61px)}
.lateral{background:var(--blanco);border-right:1px solid var(--borde);padding:20px 12px}
.lateral nav{display:flex;flex-direction:column;gap:4px;position:sticky;top:80px}
.lateral a{display:flex;align-items:center;gap:10px;padding:10px 12px;border-radius:10px;text-decoration:none;color:var(--texto);font-weight:500}
.lateral a:hover{background:var(--verde-50)}
.lateral a.activo{background:var(--verde-100);color:var(--verde-900);font-weight:700;box-shadow:inset 3px 0 0 var(--verde-700)}
.lat-icono{width:22px;text-align:center}
.lat-contador{margin-left:auto;background:var(--naranja);color:#fff;border-radius:999px;font-size:.75rem;padding:1px 8px;font-weight:700}
.panel-contenido{padding:28px 32px 48px;min-width:0}
.panel-titulo{font-size:1.6rem}
.metricas{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-bottom:20px}
.metrica{background:var(--blanco);border:1px solid var(--borde);border-radius:var(--radio);padding:18px}
.metrica-icono{width:38px;height:38px;border-radius:10px;background:var(--verde-100);display:grid;place-items:center;font-size:1.1rem;margin-bottom:10px}
.metrica strong{display:block;font-size:1.8rem;line-height:1.1}
.metrica .m-etiqueta{font-weight:600}
.metrica .m-detalle{font-size:.85rem;color:var(--texto-2)}
.grafico{display:grid;grid-template-columns:40px 1fr;gap:8px;height:240px}
.eje-y{display:flex;flex-direction:column;justify-content:space-between;font-size:.78rem;color:var(--texto-2);text-align:right;padding-bottom:28px}
.barras{display:grid;grid-auto-flow:column;grid-auto-columns:1fr;gap:12px;border-left:1px solid var(--borde);border-bottom:1px solid var(--borde);padding:0 8px;position:relative;background:repeating-linear-gradient(to top,transparent 0,transparent calc(25% - 1px),#eef1ef calc(25% - 1px),#eef1ef 25%)}
.barra-col{display:flex;flex-direction:column;justify-content:flex-end;align-items:center;position:relative}
.barra-valor{font-size:.8rem;font-weight:700;margin-bottom:4px}
.barra-rect{width:100%;max-width:46px;background:var(--verde-600);border-radius:8px 8px 0 0;min-height:2px}
.barra-col.hoy .barra-rect{background:var(--naranja)}
.barra-dia{position:absolute;bottom:-26px;font-size:.78rem;color:var(--texto-2);white-space:nowrap}
.leyenda{display:flex;gap:16px;font-size:.85rem;color:var(--texto-2);margin-top:36px;flex-wrap:wrap}
.leyenda span::before{content:"";display:inline-block;width:12px;height:12px;border-radius:3px;margin-right:6px;vertical-align:-1px;background:var(--verde-600)}
.leyenda span.l-hoy::before{background:var(--naranja)}
.leyenda span.sin-marca::before{display:none}
.estado-solicitud{display:flex;gap:14px;align-items:center;background:var(--ambar-100);border:1px solid #f3dc9f;border-radius:14px;padding:16px;margin:20px 0}
.estado-solicitud.rechazado{background:var(--rojo-100);border-color:#f3c3be}
.estado-icono{font-size:1.6rem}
.datos{display:grid;grid-template-columns:1fr 1fr;gap:18px 32px}
.dato-etiqueta{display:block;font-size:.72rem;text-transform:uppercase;letter-spacing:.06em;color:var(--texto-2);font-weight:700;margin-bottom:2px}
.dato-valor{font-weight:500;overflow-wrap:anywhere}
.negocio-cabecera{display:flex;gap:18px;align-items:center;margin-bottom:20px;flex-wrap:wrap}
.negocio-cabecera .tn-logo{width:84px;height:84px;min-width:84px}
.negocio-cabecera .tn-logo span{font-size:2.4rem}
.negocio-cabecera h2{margin:0 0 4px;font-size:1.5rem}

/* ---------- tablas ---------- */
.tabla-envoltura{overflow-x:auto;border:1px solid var(--borde);border-radius:var(--radio);background:var(--blanco)}
table.tabla{width:100%;border-collapse:collapse;font-size:.95rem}
.tabla th{text-align:left;font-size:.75rem;text-transform:uppercase;letter-spacing:.05em;color:var(--texto-2);background:var(--verde-50);padding:12px 14px;white-space:nowrap}
.tabla td{padding:12px 14px;border-top:1px solid var(--borde);vertical-align:middle}
.tabla tr:hover td{background:#fbfcfb}
.celda-producto{display:flex;align-items:center;gap:12px;min-width:200px}
.mini{width:48px;height:48px;min-width:48px;border-radius:10px;overflow:hidden;object-fit:cover}
.mini span{font-size:1.4rem}
.num{text-align:right;white-space:nowrap}
.filtro-tabla{display:flex;gap:10px;flex-wrap:wrap;margin-bottom:14px;align-items:center}
.filtro-tabla input,.filtro-tabla select{width:auto;min-width:180px}
.subtabla{margin:0;padding-left:18px;font-size:.9rem}

/* ---------- carrito y compra ---------- */
.carrito{display:grid;grid-template-columns:1fr 340px;gap:24px;align-items:start}
.grupo-negocio h3{display:flex;align-items:center;gap:8px;margin-bottom:12px}
.linea{display:grid;grid-template-columns:64px 1fr auto auto;gap:14px;align-items:center;padding:14px 0;border-top:1px solid var(--borde)}
.linea:first-of-type{border-top:0}
.linea .mini{width:64px;height:64px}
.linea-cantidad{display:flex;gap:6px;align-items:center}
.linea-cantidad input{width:70px}
.resumen{position:sticky;top:84px}
.resumen-fila{display:flex;justify-content:space-between;gap:12px;padding:6px 0}
.resumen-fila.ahorro{color:var(--verde-700);font-weight:600}
.resumen-total{display:flex;justify-content:space-between;font-size:1.3rem;font-weight:800;border-top:1px solid var(--borde);padding-top:12px;margin-top:6px}
.cupon-form{display:flex;gap:8px;margin:12px 0}
.cupon-form input{text-transform:uppercase}
.pago{display:flex;flex-direction:column;gap:10px}
.pago label{display:flex;gap:10px;align-items:center;border:2px solid var(--borde);border-radius:12px;padding:12px 14px}
.pago label.elegido{border-color:var(--verde-600);background:var(--verde-50)}
.pago label.deshabilitado{color:var(--texto-2);background:#fafafa}
.confirmacion{max-width:640px;margin:0 auto;text-align:center}
.check-grande{width:72px;height:72px;border-radius:50%;background:var(--verde-100);color:var(--verde-700);display:grid;place-items:center;font-size:2.2rem;margin:0 auto 16px;font-weight:800}
.recibo{text-align:left;border:1px dashed #c9d2cc;border-radius:12px;padding:16px;margin:16px 0}
.recibo-cabecera{display:flex;justify-content:space-between;gap:8px;flex-wrap:wrap;font-weight:700;margin-bottom:8px}
.recibo ul{margin:0;padding-left:18px}

/* ---------- diálogo ---------- */
dialog{border:0;border-radius:18px;padding:0;max-width:640px;width:calc(100% - 32px);box-shadow:0 20px 60px rgba(0,0,0,.25)}
dialog::backdrop{background:rgba(15,51,36,.45);backdrop-filter:blur(3px)}
.dialogo-cabecera{display:flex;justify-content:space-between;align-items:center;padding:18px 22px;border-bottom:1px solid var(--borde)}
.dialogo-cabecera h2{margin:0}
.dialogo-cuerpo{padding:22px;max-height:65vh;overflow:auto}
.dialogo-pie{padding:16px 22px;border-top:1px solid var(--borde);background:var(--fondo)}
.cerrar{background:transparent;border:0;font-size:1.5rem;cursor:pointer;line-height:1;padding:4px 10px;border-radius:8px}
.cerrar:hover{background:var(--fondo)}

/* ---------- documentación ---------- */
.doc{display:grid;grid-template-columns:230px 1fr;gap:32px;align-items:start}
.doc-indice{position:sticky;top:84px;display:flex;flex-direction:column;gap:2px;font-size:.92rem}
.doc-indice a{text-decoration:none;color:var(--texto-2);padding:6px 10px;border-radius:8px}
.doc-indice a:hover{background:var(--verde-50);color:var(--verde-800)}
.doc section{scroll-margin-top:80px}
.doc ul{padding-left:20px}
.doc li{margin-bottom:4px}
.hu{border:1px solid var(--borde);border-radius:12px;padding:16px;margin-bottom:14px;background:var(--blanco)}
.hu-cabecera{display:flex;justify-content:space-between;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:8px}
.hu-cabecera h3{margin:0}
.hu ol{margin:8px 0;padding-left:20px}
.hu .verificar{font-size:.9rem;background:var(--verde-50);border-radius:8px;padding:8px 12px;margin:8px 0 0}
.equipo{display:flex;gap:10px;flex-wrap:wrap}

/* ---------- pie ---------- */
.pie{background:var(--verde-900);color:#d8ebe0;margin-top:40px}
.pie-interior{display:grid;grid-template-columns:2fr 1fr 1fr 1fr;gap:24px;padding-top:36px}
.pie .marca{color:#fff}
.pie .marca-logo{background:#fff;color:var(--verde-800)}
.pie .marca-texto small{color:#a9dcbf}
.pie h4{color:#fff;margin-bottom:10px}
.pie a{display:block;color:#d8ebe0;text-decoration:none;margin-bottom:6px}
.pie a:hover{color:#fff;text-decoration:underline}
.pie a.marca{display:flex;margin-bottom:0}
.pie a.marca:hover{text-decoration:none}
.pie p{margin-top:12px;font-size:.92rem}
.pie .tenue{color:#a9c6b5}

/* ---------- adaptable ---------- */
@media (max-width:960px){
  .hero,.detalle,.busqueda,.carrito,.doc{grid-template-columns:1fr}
  .filtros,.resumen,.doc-indice{position:static}
  .metricas{grid-template-columns:repeat(2,1fr)}
  .panel{grid-template-columns:1fr}
  .lateral{border-right:0;border-bottom:1px solid var(--borde);padding:8px}
  .lateral nav{flex-direction:row;overflow-x:auto;position:static}
  .lateral a{white-space:nowrap}
  .panel-contenido{padding:20px 16px 40px}
  .pie-interior{grid-template-columns:1fr 1fr}
  .acceso{grid-template-columns:1fr}
}
@media (max-width:640px){
  .hero{padding:24px}
  .nav-principal{order:3;width:100%;overflow-x:auto;flex-wrap:nowrap}
  .fila,.fila-3,.datos,.roles{grid-template-columns:1fr}
  .metricas{grid-template-columns:1fr 1fr}
  .linea{grid-template-columns:56px 1fr;}
  .saludo-texto,.nav-carrito-texto{display:none}
  .acceso-form,.acceso-marca{padding:24px}
  .tarjeta{padding:18px}
  .pie-interior{grid-template-columns:1fr}
}
""";

    static final String JS = """
(function () {
  'use strict';
  // Mostrar u ocultar contraseña (mejora pedida en la revisión del prototipo).
  document.addEventListener('click', function (e) {
    var ojo = e.target.closest('[data-ojo]');
    if (ojo) {
      var campo = document.getElementById(ojo.getAttribute('data-ojo'));
      var mostrar = campo.type === 'password';
      campo.type = mostrar ? 'text' : 'password';
      ojo.classList.toggle('activo', mostrar);
      ojo.setAttribute('aria-label', mostrar ? 'Ocultar contraseña' : 'Mostrar contraseña');
      return;
    }
    var abrir = e.target.closest('[data-abrir]');
    if (abrir) {
      var d = document.getElementById(abrir.getAttribute('data-abrir'));
      if (d && d.showModal) { d.showModal(); }
      return;
    }
    var cerrar = e.target.closest('[data-cerrar]');
    if (cerrar) {
      var dlg = cerrar.closest('dialog');
      if (dlg) { dlg.close(); }
    }
  });

  // Confirmación antes de acciones destructivas.
  document.addEventListener('submit', function (e) {
    var msg = e.target.getAttribute('data-confirmar');
    if (msg && !window.confirm(msg)) { e.preventDefault(); }
  });

  // Registro: el formulario del negocio aparece al elegir el rol Emprendedor (HU-04).
  function actualizarRol() {
    var f = document.querySelector('[data-registro]');
    if (!f) { return; }
    var r = f.querySelector('input[name=rol]:checked');
    f.classList.toggle('es-emprendedor', !!r && r.value === 'EMPRENDEDOR');
  }
  document.addEventListener('change', function (e) {
    if (e.target.name === 'rol') { actualizarRol(); }
    if (e.target.hasAttribute('data-autoenviar')) { e.target.form.submit(); }
  });
  actualizarRol();

  // Diálogo que debe abrirse al cargar (p. ej. tras un error al denegar).
  var auto = document.querySelector('dialog[data-abrir-al-cargar]');
  if (auto && auto.showModal) { auto.showModal(); }
})();
""";
}
