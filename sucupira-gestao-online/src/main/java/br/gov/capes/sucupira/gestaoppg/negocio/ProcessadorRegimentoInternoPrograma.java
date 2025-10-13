package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.RegimentoInternoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimentoInternoPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao {@link br.gov.capes.sucupira.gestaoppg.dominio.RegimentoInternoPrograma}
 * @author Leonardo
 */
@Stateless
public class ProcessadorRegimentoInternoPrograma extends ProcessadorSucupira {

    @Inject
    private EnvioArquivoService envioArquivoService;

    @Inject
    private RegimentoInternoProgramaDao regimentoInternoProgramaDao;

  public void salvarAlterar(RegimentoInternoPrograma regimentoInternoPrograma) throws NegocioException, DAOException{
      regimentoInternoPrograma.setDsUsuarioUltimaAlteracao(getInfoUsuario().getUsuario().getLogin());
      regimentoInternoPrograma.setDhUltimaAlteracao(new Date());

      if (regimentoInternoPrograma.getArquivo().getId() == 0) {
          long idArquivo = envioArquivoService.inserirArquivo(regimentoInternoPrograma.getArquivo(), getUsuarioLogado().getId(),
                  getUsuarioLogado().getLogin(), TipoDocumento.REGIMENTO_REGULAMENTO_CURSO);
          regimentoInternoPrograma.setIdDocumento(idArquivo);
      }
      save(regimentoInternoPrograma);
  }

  public void removeRegimento(RegimentoInternoPrograma regimentoInternoPrograma) throws DAOException {
      remove(regimentoInternoPrograma);
  }

}
