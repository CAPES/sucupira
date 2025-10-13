package br.gov.capes.sucupira.lattes.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorEntidadeRelacionamento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorParticipanteLattes extends ProcessadorEntidadeRelacionamento{
	
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/**
	 * Reponsável por criar o registro de participante externo.
	 * 
	 * @param programaIes
	 * @param dataProducao
	 * @param pessoaLattes
	 * @return
	 * @throws DAOException
	 */
	public RelacionamentoPessoa saveParticipanteExterno(ProgramaInstituicaoEnsino programaIes, Date dataProducao, Pessoa pessoaLattes) throws DAOException {
		RelacionamentoPessoa relacionamento = obterRelacionamento(programaIes.getInstituicaoEnsino(), pessoaLattes);
		
		ParticipanteProgramaIes participanteProgramaIes = new ParticipanteProgramaIes();
		participanteProgramaIes.setProgramaInstituicaoEnsino(programaIes);							
		participanteProgramaIes.setRelacionamentoPessoa(relacionamento);
		participanteProgramaIes.setPrograma(programaIes.getPrograma());
		
		ParticipanteProgramaIes participanteFromDb = getDao(ParticipanteExternoDao.class).findParticipanteByRelacionamentoProgIes(relacionamento.getId(), programaIes.getId());
		
		if(isEmpty(participanteFromDb)){
			save(participanteProgramaIes);
			
			TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
			tppe.setDataInicio(dataProducao != null ? dataProducao : new Date());
			tppe.setDataFim(null);
			tppe.setParticipanteProgramaIes(participanteProgramaIes);
			tppe.setTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR));
			save(tppe);
		}
		else{
			int ano = dataProducao != null ? CalendarUtil.getAno(dataProducao) : CalendarUtil.getAno(new Date());
			
			TipoParticipacaoParticipanteExterno tipo = getDao(TipoParticipacaoParticipanteExternoDao.class).findCoAutorByParticipanteProgramaIes(participanteFromDb.getId(), ano);
			
			if(isEmpty(tipo)){
				tipo = new TipoParticipacaoParticipanteExterno();
				tipo.setDataInicio(dataProducao);
				tipo.setDataFim(null);
				tipo.setParticipanteProgramaIes(participanteFromDb);
				tipo.setTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR));
				save(tipo);
			}else{
				getGenericDao().updateField(TipoParticipacaoParticipanteExterno.class, tipo.getId(), "dataFim", null);
			}
		}
		
		return relacionamento;
	}
	
	/**
	 * Cadastro dos participantes externos via importação do curriculo lattes.
	 * 
	 * @param instituicaoEnsino
	 * @param pessoa
	 * @return
	 * @throws DAOException
	 */
	private RelacionamentoPessoa obterRelacionamento(InstituicaoEnsino instituicaoEnsino, Pessoa pessoa) throws DAOException{
		PapelPessoa subPapel = criaAlteraPapelPessoa(pessoa.getId(), TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO);
		PapelPessoa superPapel = criaAlteraPapelPessoa(instituicaoEnsino.getId(), TipoPapelPessoa.TIPO_PAPEL_IES);

		RelacionamentoPessoa relPessoaParticipante = getDao(RelacionamentoPessoaDao.class).findBySubPapelSuperPapelTipoRelacinamento(subPapel.getId(), superPapel.getId(), TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO);
		if(isEmpty(relPessoaParticipante)){
			relPessoaParticipante = new RelacionamentoPessoa();

			TipoRelacionamentoPessoa trp = getGenericDao().findByPrimaryKey(TipoRelacionamentoPessoa.class, TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO);
			relPessoaParticipante.setTipoRelacionamento(trp);

			relPessoaParticipante.setSubPapel(subPapel);
			relPessoaParticipante.setSuperPapel(superPapel);
			relPessoaParticipante.setNrVersao(1);
			relPessoaParticipante.setDhUltimaAlteracao(new Date());
			relPessoaParticipante.setDsUsuarioUltimaAlteracao(subPapel.getDsUsuarioUltimaAlteracao());

			servicoPessoa.ativarRelacionamento(relPessoaParticipante);
			relPessoaParticipante = getGenericDao().findByPrimaryKey(relPessoaParticipante);
		}

		return relPessoaParticipante;
	}
	
	/**
	 * Criação de papeis pessoa via importação do curriculo lattes.
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	private PapelPessoa criaAlteraPapelPessoa(long idPessoa, long idTipoPapelPessoa) throws DAOException{
		PapelPessoa papel = getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(idPessoa, idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();
			Pessoa p = getGenericDao().findByPrimaryKey(Pessoa.class, idPessoa);
			papel.setPessoa(p);
			papel.setDhUltimaAlteracao(new Date());
			papel.setDsUsuarioUltimaAlteracao(p.getDsUsuarioUltimaAlteracao());
			TipoPapelPessoa tpp = getGenericDao().findByPrimaryKey(TipoPapelPessoa.class, idTipoPapelPessoa);

			papel.setTipoPapel(tpp);
			papel.setDhUltimaAlteracao(new Date());
			papel.setNrVersao(1);
			//save(papel);
			servicoPessoa.cadastrarPapel(papel);
		}
		return papel;
	}
	
}