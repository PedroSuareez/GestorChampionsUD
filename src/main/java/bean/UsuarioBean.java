package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpSession;
import model.RolUsuario;
import model.Usuario;
import repository.UsuarioRepository;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class UsuarioBean implements Serializable {

    private final UsuarioRepository repo = new UsuarioRepository();

    private String nombreLogin;
    private String passwordLogin;
    private String mensaje;

    private Usuario usuarioActivo;

    private String nuevoNombre;
    private String nuevoPassword;
    private int nuevoIdRol = 1;

    // ── Login ─────────────────────────────────────────────────
    public String login() {
        mensaje = null;
        if (nombreLogin == null || nombreLogin.trim().isEmpty() ||
            passwordLogin == null || passwordLogin.trim().isEmpty()) {
            mensaje = "Usuario y contraseña son obligatorios.";
            return null;
        }
        Usuario u = repo.login(nombreLogin.trim(), passwordLogin);
        if (u == null) {
            mensaje = "Usuario o contraseña incorrectos.";
            return null;
        }
        usuarioActivo = u;

        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(true);
        session.setAttribute("logueado", true);

        nombreLogin = null;
        passwordLogin = null;
        return "/index.xhtml?faces-redirect=true";
    }

    // ── Logout ────────────────────────────────────────────────
    public String logout() {
        usuarioActivo = null;
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
        if (session != null) {
            session.setAttribute("logueado", false);
            session.invalidate();
        }
        return "/login.xhtml?faces-redirect=true";
    }

    // ── Crear usuario (solo SUPERADMIN) ──────────────────────
    public void crearUsuario() {
        mensaje = null;
        if (!esSuperAdmin()) {
            mensaje = "No tiene permisos para esta acción.";
            return;
        }
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            mensaje = "El nombre es obligatorio.";
            return;
        }
        if (nuevoPassword == null || nuevoPassword.trim().isEmpty()) {
            mensaje = "La contraseña es obligatoria.";
            return;
        }
        boolean ok = repo.insertar(nuevoNombre.trim(), nuevoPassword, nuevoIdRol);
        if (ok) {
            mensaje     = "Usuario creado correctamente.";
            nuevoNombre = null;
            nuevoPassword = null;
            nuevoIdRol  = 1;
        } else {
            mensaje = "Error al crear el usuario. El nombre puede estar en uso.";
        }
    }

    // ── Eliminar usuario (solo SUPERADMIN) ───────────────────
    public void eliminarUsuario(int id) {
        if (!esSuperAdmin()) {
            mensaje = "No tiene permisos para esta acción.";
            return;
        }
        if (usuarioActivo != null && usuarioActivo.getId() == id) {
            mensaje = "No puede eliminar su propio usuario.";
            return;
        }
        boolean ok = repo.eliminar(id);
        mensaje = ok ? "Usuario eliminado." : "Error al eliminar.";
    }

    // ── Listas ────────────────────────────────────────────────
    public List<Usuario>    getUsuarios() { return repo.listarTodos(); }
    public List<RolUsuario> getRoles()    { return repo.listarRoles(); }

    // ── Verificaciones de rol ─────────────────────────────────
    public boolean isLogueado()   { return usuarioActivo != null; }
    public boolean esAdmin()      { return usuarioActivo != null && usuarioActivo.esAdmin(); }
    public boolean esSuperAdmin() { return usuarioActivo != null && usuarioActivo.esSuperAdmin(); }
    public boolean esViewer()     { return usuarioActivo != null && usuarioActivo.esViewer(); }

    // ── Getters y Setters ─────────────────────────────────────
    public String getNombreLogin()           { return nombreLogin; }
    public void   setNombreLogin(String n)   { this.nombreLogin = n; }

    public String getPasswordLogin()         { return passwordLogin; }
    public void   setPasswordLogin(String p) { this.passwordLogin = p; }

    public String  getMensaje()       { return mensaje; }
    public Usuario getUsuarioActivo() { return usuarioActivo; }

    public String getNuevoNombre()           { return nuevoNombre; }
    public void   setNuevoNombre(String n)   { this.nuevoNombre = n; }

    public String getNuevoPassword()         { return nuevoPassword; }
    public void   setNuevoPassword(String p) { this.nuevoPassword = p; }

    public int  getNuevoIdRol()      { return nuevoIdRol; }
    public void setNuevoIdRol(int r) { this.nuevoIdRol = r; }
}