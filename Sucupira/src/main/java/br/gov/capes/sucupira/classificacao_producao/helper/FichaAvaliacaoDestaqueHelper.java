package br.gov.capes.sucupira.classificacao_producao.helper;

import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;

@Named
public class FichaAvaliacaoDestaqueHelper  extends AbstractSucupiraHelper {

    private static final long serialVersionUID = -8245691826663419235L;


    @Inject
    private ArquivoMBean arquivoMBean;


    public FichaAvaliacaoDestaque getFichaById(long idFicha){

        FichaAvaliacaoDestaque obj = genericDao.findByPrimaryKey(FichaAvaliacaoDestaque.class, idFicha);


        if (obj.getIdDocumento() != null && obj.getIdDocumento() > 0) {
            try {
                obj.setArquivo(arquivoMBean.getArquivo(obj.getIdDocumento()));
            } catch (ServicoDocumentosException e) {
                e.printStackTrace();
            }
        }

        obj.setQuesitos(genericDao.findByField(QuesitoFichaDestaque.class, "fichaDestaque.id", idFicha, "ordem", "ASC"));
        obj.setPareceres(genericDao.findByField(ParecerFichaDestaque.class, "fichaDestaque.id", idFicha, "ordem", "ASC"));
        for (QuesitoFichaDestaque q : obj.getQuesitos()) {
            q.setItens(genericDao.findByField(ItemFichaDestaque.class, "quesito.id", q.getId(), "ordem", "ASC"));
            q.setPareceres(genericDao.findByField(ParecerFichaDestaque.class, "quesitoDestaque.id", q.getId(), "ordem", "ASC"));
        }

        return obj;
    }





}
