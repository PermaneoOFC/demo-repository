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
public class AlertaService {
    private final ConsultaEscolar consulta;

    public List<AlertaSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.ALERTA, Alerta.class, filtros).stream().map(AlertaSaida::de).toList();
    }

    public AlertaSaida buscar(Integer id) {
        return AlertaSaida.de(consulta.exigir(Recurso.ALERTA, Alerta.class, id));
    }
}
