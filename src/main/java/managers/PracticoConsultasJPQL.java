package managers;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;

public class PracticoConsultasJPQL {

    private EntityManager em;

    public PracticoConsultasJPQL(EntityManager em) {
        this.em = em;
    }

    // Ejercicio 1
    public List<Object[]> listarClientes() {
        return em.createQuery("SELECT c FROM Cliente c", Object[].class).getResultList();
    }

    // Ejercicio 2
    public List<Object[]> listarFacturasUltimoMes() {
        LocalDate fechaActual = LocalDate.now();
        LocalDate fechaInicio = fechaActual.minusMonths(1);
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT f FROM Factura f WHERE f.fecha BETWEEN :inicio AND :fin", Object[].class);
        query.setParameter("inicio", fechaInicio);
        query.setParameter("fin", fechaActual);
        return query.getResultList();
    }

    // Ejercicio 3
    public Object obtenerClienteConMasFacturas() {
        TypedQuery<Object> query = em.createQuery(
                "SELECT f.cliente FROM Factura f GROUP BY f.cliente ORDER BY COUNT(f) DESC", Object.class);
        query.setMaxResults(1);
        return query.getSingleResult();
    }

    // Ejercicio 4
    public List<Object[]> listarArticulosMasVendidos() {
        return em.createQuery(
                "SELECT fd.articulo, SUM(fd.cantidad) FROM FacturaDetalle fd " +
                        "JOIN fd.articulo a GROUP BY fd.articulo ORDER BY SUM(fd.cantidad) DESC",
                Object[].class).getResultList();
    }

    // Ejercicio 5
    public List<Object[]> facturasUltimosTresMesesPorCliente(Long idCliente) {
        LocalDate fechaActual = LocalDate.now();
        LocalDate fechaInicio = fechaActual.minusMonths(3);
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT f FROM Factura f WHERE f.cliente.id = :idCliente AND f.fecha BETWEEN :inicio AND :fin",
                Object[].class);
        query.setParameter("idCliente", idCliente);
        query.setParameter("inicio", fechaInicio);
        query.setParameter("fin", fechaActual);
        return query.getResultList();
    }

    // Ejercicio 6
    public Double montoTotalFacturadoPorCliente(Long idCliente) {
        TypedQuery<Double> query = em.createQuery(
                "SELECT SUM(f.total) FROM Factura f WHERE f.cliente.id = :idCliente", Double.class);
        query.setParameter("idCliente", idCliente);
        return query.getSingleResult();
    }

    // Ejercicio 7
    public List<Object[]> listarArticulosDeFactura(Long idFactura) {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT fd.articulo FROM FacturaDetalle fd WHERE fd.factura.id = :idFactura", Object[].class);
        query.setParameter("idFactura", idFactura);
        return query.getResultList();
    }

    // Ejercicio 8
    public Object articuloMasCaroDeFactura(Long idFactura) {
        TypedQuery<Object> query = em.createQuery(
                "SELECT fd.articulo FROM FacturaDetalle fd WHERE fd.factura.id = :idFactura " +
                        "ORDER BY fd.precioUnitario DESC", Object.class);
        query.setMaxResults(1);
        return query.getSingleResult();
    }

    // Ejercicio 9
    public Long contarTotalFacturas() {
        TypedQuery<Long> query = em.createQuery("SELECT COUNT(f) FROM Factura f", Long.class);
        return query.getSingleResult();
    }

    // Ejercicio 10
    public List<Object[]> listarFacturasConTotalMayorA(double valor) {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT f FROM Factura f WHERE f.total > :valor", Object[].class);
        query.setParameter("valor", valor);
        return query.getResultList();
    }

    // Ejercicio 11
    public List<Object[]> facturasConArticuloPorNombre(String nombreArticulo) {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT DISTINCT f FROM Factura f JOIN f.detalles fd JOIN fd.articulo a " +
                        "WHERE LOWER(a.denominacion) LIKE LOWER(:nombre)", Object[].class);
        query.setParameter("nombre", "%" + nombreArticulo + "%");
        return query.getResultList();
    }

    // Ejercicio 12
    public List<Object[]> listarArticulosPorCodigoParcial(String codigo) {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT a FROM Articulo a WHERE a.codigo LIKE :codigo", Object[].class);
        query.setParameter("codigo", "%" + codigo + "%");
        return query.getResultList();
    }

    // Ejercicio 13
    public List<Object[]> listarArticulosConPrecioMayorAlPromedio() {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT a FROM Articulo a WHERE a.precioVenta > " +
                        "(SELECT AVG(a2.precioVenta) FROM Articulo a2)", Object[].class);
        return query.getResultList();
    }

    // Ejercicio 14
    public List<Object[]> facturasConDetallesExistentes() {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT f FROM Factura f WHERE EXISTS (" +
                        "SELECT fd FROM FacturaDetalle fd WHERE fd.factura = f)", Object[].class);
        return query.getResultList();
    }
}
