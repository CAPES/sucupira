package br.gov.capes.sucupira.minter_dinter.solicitacao.negocio;

import static br.gov.capes.sucupira.minter_dinter.solicitacao.helper.TipoMinterDinterHelper.isTipoInternacional;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorSolicitacaoInstituicaoMinterDinter extends ProcessadorSucupira {
	
	@Inject
	PessoaJuridicaDao daoPessoaJuridica;
	
	@Inject
	InstituicaoEnsinoDao daoInstituicaoEnsino;
	
	public void cadastrarSolicitacao(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws NegocioException, DAOException {
		validaCadastroSolicitacao(solicitacaoMinterDinter);
		
		removerSolicitacoesInstituicoes(solicitacaoMinterDinter);
		cadastrarSolicitacoesInstituicoes(solicitacaoMinterDinter);
	}
	
	public void cadastrar(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter, ProgramaMinterDinter programaMinterDinter) throws NegocioException, DAOException {
		validaCadastro(solicitacaoMinterDinter);
		cadastrarInstituicoes(solicitacaoMinterDinter, programaMinterDinter);
	}
	
	public void validaCadastro(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws NegocioException {
		if (ValidatorUtil.isEmpty(solicitacaoMinterDinter.getInstituicoes()))
			throw new NegocioException("É necessário informar ao menos uma Instituição Receptora.");
		
		for (SolicitacaoMinterDinterInstituicao mdInst : solicitacaoMinterDinter.getInstituicoes()) {
			if (mdInst.getInstituicao().equals(solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino()))
				throw new NegocioException("A Instituição Promotora não pode ser a mesma que uma Instituição Receptora.");
				
//			if (!solicitacaoMinterDinter.getTipo().isTurmaForaSede()) {
//				InstituicaoEnsino ies = daoInstituicaoEnsino.findByPrimaryKey(InstituicaoEnsino.class, mdInst.getInstituicao().getId());
//				if (ValidatorUtil.isEmpty(ies))
//					throw new NegocioException("A solicitação de Minter/Dinter/Turma Fora de Sede só pode possuir uma Instituição que não seja uma Instituição de Ensino caso o Tipo da Solicitação seja Turma Fora de Sede.");
//			}
		}
		
		validaInstituicoesReceptoras(solicitacaoMinterDinter);
	}

	public void validaCadastroSolicitacao(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws NegocioException {
		validaCadastro(solicitacaoMinterDinter);
		validaCoordenadoresReceptoras(solicitacaoMinterDinter);
	}
	
	private void validaInstituicoesReceptoras(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws NegocioException {
		List<Long> idsPJ = new ArrayList<Long>();
		
		for (SolicitacaoMinterDinterInstituicao solicitacaoInstituicao : solicitacaoMinterDinter.getInstituicoes())
			idsPJ.add(solicitacaoInstituicao.getInstituicao().getId());
		
		List<PessoaJuridica> listaInstituicoesReceptoras = daoPessoaJuridica.findByField(PessoaJuridica.class, "id", idsPJ);
		
		for (PessoaJuridica instituicaoReceptora : listaInstituicoesReceptoras) {
			if (isTipoInternacional(solicitacaoMinterDinter.getTipo())){
				if (instituicaoReceptora.getPais().isPaisBrasil())
					throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG014.getMensagem(), solicitacaoMinterDinter.getTipo().getDescricao()));
			} else if (!instituicaoReceptora.getPais().isPaisBrasil()){
				throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG015.getMensagem(), solicitacaoMinterDinter.getTipo().getDescricao()));
			}
		}
	}
	
	private void validaCoordenadoresReceptoras(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		for (SolicitacaoMinterDinterInstituicao solicitacaoInstituicao : solicitacaoMinterDinter.getInstituicoes()) {
			if (solicitacaoInstituicao.getCoordenadorReceptora() == null){
				erros.addErro("O coordenador na Instituição Receptora não foi preenchidos.");
			} else {
				if (ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora())) {
					if (ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getNome())
						|| ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getPais())
						|| ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getDtNascimento())
						|| ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getGenero())
						|| ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getNomesAbreviados()))
					erros.addErro("Dados obrigatórios do coordenador na intituição receptora não foram preenchidos.");
				
					if (solicitacaoInstituicao.getCoordenadorReceptora().getIdentificador() != null) {
						if (ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getIdentificador().getNumero())
							|| ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getIdentificador().getPaisExpedidor())
							|| ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getIdentificador().getTipo()))
							erros.addErro("Dados obrigatórios do coordenador na intituição receptora não foram preenchidos.");
					} else
						erros.addErro("Dados obrigatórios do coordenador na intituição receptora não foram preenchidos.");
				}
				
				if (solicitacaoInstituicao.getCoordenadorReceptora().getCorreioEletronico() != null){
					if (ValidatorUtil.isEmpty(solicitacaoInstituicao.getCoordenadorReceptora().getCorreioEletronico().getDsCorreioEletronico()))
						erros.addErro("Dados obrigatórios do coordenador na intituição receptora não foram preenchidos.");
				} else
					erros.addErro("Dados obrigatórios do coordenador na intituição receptora não foram preenchidos.");
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	public void cadastrarInstituicoes(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter, ProgramaMinterDinter programaMinterDinter) throws DAOException {
		for (SolicitacaoMinterDinterInstituicao solInst : solicitacaoMinterDinter.getInstituicoes()) {
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setInstituicao(solInst.getInstituicao());
			mdInst.setProgramaMinterDinter(programaMinterDinter);
			
			save(mdInst);
		}
	}
	
	private void cadastrarSolicitacoesInstituicoes(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws DAOException {
		for (SolicitacaoMinterDinterInstituicao solicitacaoInstituicao : solicitacaoMinterDinter.getInstituicoes()) {
			if (ValidatorUtil.isEmpty(solicitacaoInstituicao)) {
				solicitacaoInstituicao.setSolicitacaoMinterDinter(solicitacaoMinterDinter);
				
				if(solicitacaoInstituicao.getIesResponsavel())
					solicitacaoInstituicao.setIesResponsavel(true);
				else
					solicitacaoInstituicao.setIesResponsavel(false);
				
				save(solicitacaoInstituicao);
			}
		}
	}
	
	private void removerSolicitacoesInstituicoes(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) throws DAOException {
		List<SolicitacaoMinterDinterInstituicao> instituicoesBanco = getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", solicitacaoMinterDinter.getId());
		for (SolicitacaoMinterDinterInstituicao solicitacaoInstituicao : instituicoesBanco) {
			if (!solicitacaoMinterDinter.getInstituicoes().contains(solicitacaoInstituicao))
				remove(solicitacaoInstituicao);
		}
	}

}