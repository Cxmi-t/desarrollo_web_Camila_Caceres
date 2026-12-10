package cl.uchile.dcc.cc5002.Tarea4.repository;

import cl.uchile.dcc.cc5002.Tarea4.model.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogRepository extends JpaRepository<LogEntry, Long> {

    List<LogEntry> findAllByOrderByFechaDescIdDesc();
}