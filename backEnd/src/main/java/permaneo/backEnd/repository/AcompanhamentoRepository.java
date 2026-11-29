
package permaneo.backEnd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import permaneo.backEnd.model.Acompanhamento;

import java.util.List;

@Repository
public interface AcompanhamentoRepository
        extends JpaRepository<Acompanhamento, Integer> {

    // Busca todos os acompanhamentos de um aluno
    List<Acompanhamento> findByIdAluno(Integer idAluno);

    // Busca acompanhamentos de uma instituição
    List<Acompanhamento> findByIdInstituicao(Integer idInstituicao);

    // Busca acompanhamentos pelo status
    List<Acompanhamento> findByStatusAcompanhamento(
            String statusAcompanhamento
    );

    // Busca acompanhamentos de um aluno em uma instituição
    List<Acompanhamento> findByIdAlunoAndIdInstituicao(
            Integer idAluno,
            Integer idInstituicao
    );
}
