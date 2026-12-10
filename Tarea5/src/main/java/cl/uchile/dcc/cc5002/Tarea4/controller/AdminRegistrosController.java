package cl.uchile.dcc.cc5002.Tarea4.controller;

import cl.uchile.dcc.cc5002.Tarea4.model.LogEntry;
import cl.uchile.dcc.cc5002.Tarea4.model.Registro;
import cl.uchile.dcc.cc5002.Tarea4.repository.LogRepository;
import cl.uchile.dcc.cc5002.Tarea4.repository.RegistroRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AdminRegistrosController {

    private final RegistroRepository registroRepository;
    private final LogRepository logRepository;

    public AdminRegistrosController(RegistroRepository registroRepository,
                                    LogRepository logRepository) {
        this.registroRepository = registroRepository;
        this.logRepository = logRepository;
    }

    private String normalizarUrlArchivo(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.isBlank()) {
            return "";
        }
        String limpia = rutaArchivo.replace("\\", "/").trim();
        if (limpia.startsWith("static/")) {
            limpia = limpia.substring("static/".length());
        }
        if (!limpia.startsWith("/")) {
            limpia = "/" + limpia;
        }
        return limpia;
    }

    private boolean esVideo(String nombreArchivo, String rutaArchivo) {
        String base = (nombreArchivo != null && !nombreArchivo.isBlank()) ? nombreArchivo : rutaArchivo;
        if (base == null) return false;
        String lower = base.toLowerCase();
        return lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".ogg") || lower.endsWith(".mov");
    }

    @GetMapping({"/admin-registros", "/admin-registros/"})
    public String verAdminRegistros(Model model) {
        List<Registro> registros = registroRepository.listarOrdenadosPorAvistamientoDesc();

        List items = registros.stream().map(r -> {
            var av = r.getAvistamiento();
            var vol = (av != null) ? av.getVoluntario() : null;
            var com = (vol != null) ? vol.getComuna() : null;

            String urlWeb = normalizarUrlArchivo(r.getRutaArchivo());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId());
            map.put("nombreArchivo", r.getNombreArchivo());
            map.put("urlWeb", urlWeb);
            map.put("esVideo", esVideo(r.getNombreArchivo(), r.getRutaArchivo()));
            map.put("fechaHora", (av != null) ? av.getFechaHora() : null);
            map.put("comuna", (com != null) ? com.getNombre() : "");
            map.put("email", (vol != null) ? vol.getEmail() : "");
            map.put("eliminado", r.getEliminado() != null && r.getEliminado() == 1);
            return map;
        }).toList();

        model.addAttribute("registros", items);
        return "admin-registros";
    }

    @PostMapping("/admin-registros/{id}/eliminar")
    @Transactional
    public String eliminarRegistro(@PathVariable("id") Integer id,
                                   @RequestParam("motivo") String motivo,
                                   RedirectAttributes redirectAttributes) {
        String motivoLimpio = (motivo != null) ? motivo.trim() : "";

        if (motivoLimpio.length() < 5 || motivoLimpio.length() > 200) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "El motivo es obligatorio y debe tener entre 5 y 200 caracteres.");
            return "redirect:/admin-registros";
        }

        Registro registro = registroRepository.findById(id).orElse(null);
        if (registro == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "No se encontró el registro #" + id + ".");
            return "redirect:/admin-registros";
        }

        registro.setEliminado(1);
        registroRepository.save(registro);

        String mensajeLog = "eliminado registro " + registro.getId() + " por usuario admin, motivo: " + motivoLimpio;
        if (mensajeLog.length() > 300) {
            mensajeLog = mensajeLog.substring(0, 300);
        }

        LogEntry logEntry = new LogEntry();
        logEntry.setFecha(LocalDateTime.now());
        logEntry.setMensaje(mensajeLog);
        logRepository.save(logEntry);

        redirectAttributes.addFlashAttribute("exitoMsg",
                "Registro #" + registro.getId() + " marcado como eliminado y registrado en el log.");
        return "redirect:/admin-registros";
    }

    @GetMapping({"/mensajes-log", "/mensajes-log/"})
    public String verMensajesLog(Model model) {
        List<LogEntry> logs = logRepository.findAllByOrderByFechaDescIdDesc();
        model.addAttribute("logs", logs);
        return "mensajes-log";
    }

    @GetMapping({"/estadisticas-registros", "/estadisticas-registros/"})
    public String verEstadisticasRegistros(Model model) {
        long eliminados = registroRepository.countByEliminado(1);
        long total = registroRepository.count();
        long vigentes = Math.max(0, total - eliminados);

        model.addAttribute("vigentes", vigentes);
        model.addAttribute("eliminados", eliminados);
        return "estadisticas-registros";
    }
}