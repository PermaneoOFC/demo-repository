package permaneo.backEnd.service;

import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import permaneo.backEnd.dto.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.security.Sessao;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlertaDestinatarioService {
    private final ConsultaEscolar consulta;

    public List<AlertaDestinatarioSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.ALERTA_DESTINATARIO, AlertaDestinatario.class, filtros).stream().map(AlertaDestinatarioSaida::de).toList();
    }

    public AlertaDestinatarioSaida buscar(Integer id) {
        return AlertaDestinatarioSaida.de(consulta.exigir(Recurso.ALERTA_DESTINATARIO, AlertaDestinatario.class, id));
    }
}
