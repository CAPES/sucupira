package br.gov.capes.sucupira.avaliacao.negocio;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDocumentoAdicionalDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoInformacaoAdicionalDao;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumentoAdicional;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInformacaoAdicional;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

import javax.ejb.Stateless;
import javax.inject.Inject;
import java.util.Date;

@Stateless
public class ProcessadorRecursoInformacaoAdicional extends ProcessadorSucupira {

    @Inject
    private RecursoInformacaoAdicionalDao recursoDao;

    @Inject
    private RecursoDocumentoAdicionalDao recursoDocumentoDao;

    @Inject
    private EnvioArquivoService servicoDocumento;

    public void cadastra(RecursoInformacaoAdicional informacaoAdicional) throws NegocioException, DAOException {
        Integer ultimaVersao = recursoDao.findMaxVersaoByRecurso(informacaoAdicional.getRecurso().getId());

        informacaoAdicional.setVersao(ultimaVersao+1);
        informacaoAdicional.setDataInclusao(new Date());
        save(informacaoAdicional);

        gerenciaDocumentos(informacaoAdicional);
    }

    private void gerenciaDocumentos(RecursoInformacaoAdicional recurso) throws DAOException {
        if (ValidatorUtil.isNotEmpty(recurso.getDocumentos())){
            for (RecursoDocumentoAdicional rd : recurso.getDocumentos()) {
                if (rd.getId() == 0) {
                    long idArquivo = servicoDocumento.inserirArquivo(rd.getArquivo(), getUsuarioLogado().getId(), getUsuarioLogado().getLogin(), TipoDocumento.OFICIO_SOLICITACAO_REVISAO_NOTA);
                    rd.getArquivo().setId(idArquivo);
                    rd.setRecursoInformacaoAdicional(recurso);
                    rd.setIdDocumento(idArquivo);

                    save(rd);
                }
            }
        }
    }
}
