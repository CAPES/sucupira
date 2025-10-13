package br.gov.capes.sucupira.minter_dinter.solicitacao.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;

public class ProcessadorSolicitacaoInstituicaoMinterDinterTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorSolicitacaoInstituicaoMinterDinter processadorSolicitacaoInstituicaoMinterDinter;
	
	@Mock
	PessoaJuridicaDao daoPessoaJuridica;
	
	@Mock
	InstituicaoEnsinoDao daoInstituicaoEnsino;

	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		
		when(daoPessoaJuridica.findByField(PessoaJuridica.class, "id", new ArrayList<Long>(){{add(2L);}}))
			.thenReturn(new ArrayList<PessoaJuridica>(){{add(getPessoaJuridica(2, Pais.PAIS_BRASIL));}});
		
		for (SolicitacaoMinterDinterInstituicao mdInst : solicitacao.getInstituicoes())
			when(daoInstituicaoEnsino.findByPrimaryKey(InstituicaoEnsino.class, mdInst.getInstituicao().getId())).thenReturn(getInstituicao(1, Pais.PAIS_BRASIL));
		
		List<Long> idsPJ = new ArrayList<Long>();
		for (SolicitacaoMinterDinterInstituicao solicitacaoInstituicao : solicitacao.getInstituicoes())
			idsPJ.add(solicitacaoInstituicao.getInstituicao().getId());
	}
	
	private SolicitacaoProgramaMinterDinter getSolicitacaoMinterDinter(long modalidade, long tipo) {

		SolicitacaoProgramaMinterDinter solicitacao = new SolicitacaoProgramaMinterDinter();
		solicitacao.setTipo(new TipoMinterDinter(tipo));
		solicitacao.setDataInicio(CalendarUtil.incrementarDias(1));
		
		PessoaFisica promotor = new PessoaFisica(1);
		promotor.setNmPessoa("COORDENADOR PROMOTOR");
		
		PessoaFisicaPre receptor = new PessoaFisicaPre();
		receptor.setId(1);
		receptor.setNome("COORDENADOR RECEPTOR");
		receptor.setCorreioEletronico(new CorreioEletronicoPre());
		receptor.getCorreioEletronico().setId(1);
		receptor.getCorreioEletronico().setDsCorreioEletronico("teste@teste.com");
		receptor.setNomesAbreviados(new ArrayList<NomeAbntPre>());
		receptor.getNomesAbreviados().add(new NomeAbntPre("teste"));
		receptor.setIdentificador(new IdentificadorRegistradoPre());
		receptor.getIdentificador().setNumero("123456");
		
		SolicitacaoCoordenador sol = new SolicitacaoCoordenador();
		sol.setTipo(new TipoSolicitacao());
		sol.getTipo().setId(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE);
		sol.setProgramaInstituicaoEnsino(getProgramaInstituicaoEnsino(modalidade));
		sol.setDescricao("DESCRIÇÃO");
		sol.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		sol.getDocumentos().add(getSolicitacaoDocumento());
		sol.setObservacao("TESTE");
		
		SolicitacaoMinterDinterInstituicao inst = new SolicitacaoMinterDinterInstituicao();
		inst.setId(1);
		inst.setInstituicao(getInstituicao(2, Pais.PAIS_BRASIL));
		inst.setCoordenadorReceptora(receptor);
		solicitacao.getInstituicoes().add(inst);
		
		solicitacao.setCoordenadorPromotora(promotor);
		solicitacao.setSolicitacao(sol);
		return solicitacao;
	}
	
	private ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino(long modalidade){
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		programaIes.getPrograma().setModalidade(new ProgramaModalidade(modalidade));
		programaIes.getPrograma().getModalidade().setNome(ProgramaModalidade.getNomeById(modalidade));
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		return programaIes;
	}
	
	private InstituicaoEnsino getInstituicao(long id, long idPais) {
		InstituicaoEnsino ies = new InstituicaoEnsino();
		ies.setId(id);
		ies.setPais(new Pais(idPais));

		return ies;
	}
	
	private PessoaJuridica getPessoaJuridica(long id, long idPais) {
		PessoaJuridica pj = new PessoaJuridica();
		pj.setId(id);
		pj.setPais(new Pais(idPais));

		return pj;
	}
	
	private SolicitacaoDocumento getSolicitacaoDocumento(){
		SolicitacaoDocumento documento = new SolicitacaoDocumento();
		documento.setArquivo(new Arquivo(0));
		documento.getArquivo().setNome("TESTE.PDF");
		documento.getArquivo().setTamanho(ArquivoUtil.mbyteToByte(5));
		
		return documento;
	}
	
	@Test
	public final void cadastro_solicitacaoMinterInternacionalParaInstituicaoReceptoraNacional_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER_INTERNACIONAL);
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG014.getMensagem(),solicitacao.getTipo().getDescricao()));
		
		processadorSolicitacaoInstituicaoMinterDinter.cadastrarSolicitacao(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoMinterParaInstituicaoReceptoraEstrangeira_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		
		when(daoPessoaJuridica.findByField(PessoaJuridica.class, "id", new ArrayList<Long>(){{add(2L);}}))
			.thenReturn(new ArrayList<PessoaJuridica>(){{add(getInstituicao(2, Pais.PAIS_BRASIL));add(getInstituicao(3, 67));}});
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG015.getMensagem(),solicitacao.getTipo().getDescricao()));
		
		processadorSolicitacaoInstituicaoMinterDinter.cadastrarSolicitacao(solicitacao);
	}
	
//não há um novo tipo correspondente com turma fora de sede	
//	@Test
//	public final void cadastro_solicitacaoInstituicaoReceptoraJuridicaParaTipoQueNaoSejaForaDeSede_exception() throws NegocioException, DAOException, ArqException {
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
//		
//		SolicitacaoMinterDinterInstituicao inst = new SolicitacaoMinterDinterInstituicao();
//		inst.setId(2);
//		inst.setInstituicao(getInstituicao(3, Pais.PAIS_BRASIL));
//		solicitacao.getInstituicoes().add(inst);
//		
//		for (SolicitacaoMinterDinterInstituicao mdInst : solicitacao.getInstituicoes()) {
//			when(daoInstituicaoEnsino.findByPrimaryKey(mdInst.getInstituicao())).thenReturn(null);
//		}
//		
//		lancaNegocioException("A solicitação de Minter/Dinter/Turma Fora de Sede só pode possuir uma Instituição que não seja uma Instituição de Ensino caso o Tipo da Solicitação seja Turma Fora de Sede.");
//		
//		processadorSolicitacaoInstituicaoMinterDinter.cadastrarSolicitacao(solicitacao);
//	}
	
	@Test
	public final void cadastro_solicitacaoInstituicaoPromotoraIgualInstituicaoReceptora_exception() throws NegocioException, DAOException, ArqException {
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		
		SolicitacaoMinterDinterInstituicao inst = new SolicitacaoMinterDinterInstituicao();
		inst.setId(2);
		inst.setInstituicao(getInstituicao(1, Pais.PAIS_BRASIL));
		solicitacao.getInstituicoes().add(inst);
		
		lancaNegocioException("A Instituição Promotora não pode ser a mesma que uma Instituição Receptora.");
		
		processadorSolicitacaoInstituicaoMinterDinter.cadastrarSolicitacao(solicitacao);
	}

}