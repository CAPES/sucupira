package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.negocio.RelacionamentoPessoaHelper;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.discentelegado.dao.DiscenteLegadoPersistDao;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ServicoPessoaBolsa extends ProcessadorSucupira {

    @Inject
    private DiscenteLegadoPersistDao discenteLegadoPersistDao;

    @Inject
    private ServicoPessoa servicoPessoa;

    @Inject
    private RelacionamentoPessoaHelper relacionamentoHelper;

    @Inject
    private RelacionamentoPessoaDao relacionamentoPessoaDao;

    public void associarBolsaDeclaratoriaPosDoc(PosDoc posDoc, List<PessoaBolsaLegado> listaBolsas) throws DAOException {
        for (PessoaBolsaLegado bolsa : listaBolsas) {
            if (ValidatorUtil.isEmpty(bolsa.getId()))
                bolsa.setDataSituacao(new Date());

            bolsa.setInstituicaoEnsino(posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino());
            bolsa.setPrograma(posDoc.getPrograma().getId());
            bolsa.setIdNivelBolsa(PessoaBolsaLegado.getIdNivelBolsaByNivelAcademico(GrauAcademico.POS_DOC));

            if (bolsa.isCancelada())
                bolsa.setDataSituacao(bolsa.getFimBolsa());

            bolsa.setDataUltAlteracao(new Date());
            bolsa.setUsuarioUltAlteracao(getUsuarioLogado().getLogin());

            if (ValidatorUtil.isEmpty(bolsa.getRelacionamento()))
                bolsa.setRelacionamento(relacionamentoHelper.obterRelacionamento(bolsa.getRelacionamento().getSuperPapel().getPessoa(), TipoPapelPessoa.TIPO_AGENCIA_FOMENTO,
                        posDoc.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_VINCULO_TRABALHO, TipoRelacionamentoPessoa.TIPO_BOLSA, getUsuarioLogado()));
            else {
                bolsa.setRelacionamento(relacionamentoPessoaDao.findByRelacinamentoPessoa(bolsa.getRelacionamento().getId()));
                bolsa.getRelacionamento().setSuperPapel(bolsa.getRelacionamento().getSuperPapel());
                bolsa.getRelacionamento().setDhUltimaAlteracao(new Date());
                bolsa.getRelacionamento().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

                servicoPessoa.ativarRelacionamento(bolsa.getRelacionamento());
            }

            discenteLegadoPersistDao.saveUpdateBolsa(bolsa);
        }
    }
}