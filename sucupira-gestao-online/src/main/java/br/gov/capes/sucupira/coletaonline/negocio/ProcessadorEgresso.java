package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.validador.EgressoValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

@Stateless
public class ProcessadorEgresso extends ProcessadorPessoa {


    @Inject
    private RelacionamentoPessoaDao relacionamentoPessoaDao;

    @Inject
    private PapelPessoaDao papelDao;

    @Inject
    private EgressoDao egressoDao;
	
	@Inject
	private EgressoValidador validador;

    /**
     * Responsável por obter um papel pessoa baseado na pessoa e o tipo do papel
     *
     * @param pessoa
     * @param idTipoPapelPessoa
     * @return
     * @throws DAOException
     */
    private PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa) {
        PapelPessoa papel = papelDao.findProjetadoByPessoaTipoPapel(pessoa.getId(), idTipoPapelPessoa);

        if (ValidatorUtil.isEmpty(papel)) {
            papel = new PapelPessoa();
            papel.setPessoa(pessoa);
            papel.setDhUltimaAlteracao(new Date());
            papel.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

            papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
            papel.setNrVersao(1);

            servicoPessoa.cadastrarPapel(papel);
        }

        return papel;
    }

    /**
     * Responsável por obter um relacionamento para o {@link Discente}
     *
     * @param discente
     * @throws DAOException
     */
    private RelacionamentoPessoa obterRelacionamento(Pessoa pessoa, ProgramaInstituicaoEnsino pies) {
        PapelPessoa subP = obterPapelPessoa(pessoa, TipoPapelPessoa.TIPO_PAPEL_EGRESSO);
        PapelPessoa superP = obterPapelPessoa(pies.getInstituicaoEnsino(), TipoPapelPessoa.TIPO_PAPEL_IES);

        RelacionamentoPessoa rel = relacionamentoPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(pessoa.getId(), subP.getTipoPapel().getId(),
                pies.getInstituicaoEnsino().getId(), superP.getTipoPapel().getId(),TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO);

        if(isEmpty(rel)){
            rel = new RelacionamentoPessoa();
            rel.setSubPapel(subP);
            rel.setSuperPapel(superP);
            rel.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
            TipoRelacionamentoPessoa trp = new TipoRelacionamentoPessoa();
            trp.setId(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO);
            rel.setTipoRelacionamento(trp);
        }

        servicoPessoa.ativarRelacionamento(rel);
        return rel;
    }


    public Egresso cadastrarEgresso(Discente discente, TrabalhoConclusao trabalho) throws DAOException {

        Egresso egressoBanco = egressoDao.findEgressoByDiscente(discente.getId());
        Egresso egresso = null;

        Date dataTitulacao = trabalho.getProducao().getDataProducao();

        if(ValidatorUtil.isEmpty(egressoBanco)) {
            egresso = new Egresso();
            egresso.setDiscente(discente);
            egresso.setProgramaInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
            egresso.setRelacionamentoPessoa(obterRelacionamento(discente.getPessoa(),egresso.getProgramaInstituicaoEnsino()));
            egresso.setPrograma(discente.getPrograma());
            egresso.setAno(CalendarUtil.getAno(dataTitulacao));
            egresso.setTrabalhoConclusao(trabalho);
            save(egresso);
        } else {
            getGenericDao().updateField(Egresso.class,egressoBanco.getId(),"ano",CalendarUtil.getAno(dataTitulacao));
            egresso = egressoBanco;
        }
        return egresso;
    }
    
    public void remover(Egresso egresso) throws NegocioException, DAOException{
    	validador.validaRemocao(egresso);
    	
    	remove(egresso);
    }
    
}
