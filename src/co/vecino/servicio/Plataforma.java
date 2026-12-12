package co.vecino.servicio;

import co.vecino.datos.Repositorio;

/** Punto de acceso único a los servicios de negocio de Vecino. */
public class Plataforma {
    private final Repositorio repo;
    private final EmprendimientoServicio emprendimientos;
    private final AuthServicio auth;
    private final ProductoServicio productos;
    private final CuponServicio cupones;
    private final PedidoServicio pedidos;
    private final ReporteServicio reportes;

    public Plataforma(Repositorio repo) {
        this.repo = repo;
        this.emprendimientos = new EmprendimientoServicio(repo);
        this.auth = new AuthServicio(repo, emprendimientos);
        this.productos = new ProductoServicio(repo, emprendimientos);
        this.cupones = new CuponServicio(repo, emprendimientos);
        this.pedidos = new PedidoServicio(repo, productos, cupones);
        this.reportes = new ReporteServicio(repo, emprendimientos);
    }

    public Repositorio repo() { return repo; }
    public EmprendimientoServicio emprendimientos() { return emprendimientos; }
    public AuthServicio auth() { return auth; }
    public ProductoServicio productos() { return productos; }
    public CuponServicio cupones() { return cupones; }
    public PedidoServicio pedidos() { return pedidos; }
    public ReporteServicio reportes() { return reportes; }
}
