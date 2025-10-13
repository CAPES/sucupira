package br.gov.capes.sucupira.pcn.negocio;

import static org.mockito.Mockito.when;

import java.util.Arrays;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class ProcessadorPropostaIesTest extends AbstractSucupiraTeste {

	@InjectMocks
	ProcessadorPropostaIes processador;
	
	@Mock
	ProgramaInstituicaoEnsinoDao daoProgramaIes;
	
	@Override
	public void inicializaProcessador() {

	}

	@Override
	public void inicializaDao() {
		
	}
	
	@Test
	public final void cadastro_propostaNaoPreenchida_excetion() throws NegocioException, DAOException {
		lancaNegocioException("Dados Obridatórios não preenchidos.");
		
		processador.cadastrar(null);
	}
	
	@Test
	public final void cadastro_propostaIesNaoPreenchida_excetion() throws NegocioException, DAOException {
		lancaNegocioException("É necessário informar pelo menos uma instituição participante.");
		
		PropostaPrograma proposta = new PropostaPrograma(1);
				
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_IesNaoPreenchida() throws NegocioException, DAOException {
		lancaNegocioException("É necessário informar uma instituição de ensino para associa-la a proposta.");
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		PropostaInstituicaoEnsino pies_1 = new PropostaInstituicaoEnsino();
		pies_1.setId(1);
		pies_1.setInstituicao(new InstituicaoEnsino());
		proposta.setInstituicoes(Arrays.asList(pies_1));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_semIesPrincipal() throws NegocioException, DAOException {
		lancaNegocioException("Deve existir uma instituição de ensino principal associada à proposta.");
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		PropostaInstituicaoEnsino pies_1 = new PropostaInstituicaoEnsino();
		pies_1.setId(1);
		pies_1.setInstituicao(new InstituicaoEnsino(1));
		
		PropostaInstituicaoEnsino pies_2 = new PropostaInstituicaoEnsino();
		pies_2.setInstituicao(new InstituicaoEnsino(2));
		proposta.setInstituicoes(Arrays.asList(pies_1,pies_2));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_maisDeUmaIesPrincipais() throws NegocioException, DAOException {
		lancaNegocioException("Deve existir apenas uma instituição de ensino principal associada à proposta.");
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		PropostaInstituicaoEnsino pies_1 = new PropostaInstituicaoEnsino();
		pies_1.setId(1);
		pies_1.setPrincipal(true);
		pies_1.setInstituicao(new InstituicaoEnsino(1));
		
		PropostaInstituicaoEnsino pies_2 = new PropostaInstituicaoEnsino();
		pies_2.setPrincipal(true);
		pies_2.setInstituicao(new InstituicaoEnsino(2));
		proposta.setInstituicoes(Arrays.asList(pies_1,pies_2));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_IesJáAssociada() throws NegocioException, DAOException {
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		PropostaInstituicaoEnsino pies_1 = new PropostaInstituicaoEnsino();
		pies_1.setId(1);
		pies_1.setInstituicao(new InstituicaoEnsino(1));
		PropostaInstituicaoEnsino pies_2 = new PropostaInstituicaoEnsino();
		pies_2.setInstituicao(new InstituicaoEnsino(1));
		pies_2.getInstituicao().setNmPessoa("Instituição de Ensino");
		pies_2.getInstituicao().setSgInstituicaoEnsino("IES");
		proposta.setInstituicoes(Arrays.asList(pies_1,pies_2));
		
		lancaNegocioException("A Instituição de Ensino "+pies_2.getInstituicao().getNomeSigla()+" já encontra-se associada à Proposta.");
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoNovoProgramaEmAssociacaoAdicionandoNovaIes() throws NegocioException, DAOException {
		lancaNegocioException("A proposta em forma associativa só pode ser vinculada à programa de pós-graduação que possua as mesmas Instituições do programa em funcionamento.");
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setPrograma(new Programa(1));
		
		PropostaInstituicaoEnsino pies_1 = new PropostaInstituicaoEnsino();
		pies_1.setId(1);
		pies_1.setPrincipal(true);
		pies_1.setInstituicao(new InstituicaoEnsino(1));
		
		PropostaInstituicaoEnsino pies_2 = new PropostaInstituicaoEnsino();
		pies_2.setInstituicao(new InstituicaoEnsino(2));
		
		proposta.setInstituicoes(Arrays.asList(pies_1,pies_2));

		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino(1);
		pies.setInstituicaoEnsino(pies_1.getInstituicao());
		
		when(daoProgramaIes.findByPrograma(proposta.getPrograma().getId())).thenReturn(Arrays.asList(pies));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void remocao_propostaCursoNovoProgramaEmAssociacaoRemovendoIesParticipante() throws NegocioException, DAOException {
		lancaNegocioException("A proposta em forma associativa só pode ser vinculada à programa de pós-graduação que possua as mesmas Instituições do programa em funcionamento.");
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setPrograma(new Programa(1));
		
		PropostaInstituicaoEnsino pies_1 = new PropostaInstituicaoEnsino();
		pies_1.setId(1);
		pies_1.setPrincipal(true);
		pies_1.setInstituicao(new InstituicaoEnsino(1));
		
		PropostaInstituicaoEnsino pies_2 = new PropostaInstituicaoEnsino();
		pies_2.setInstituicao(new InstituicaoEnsino(2));
		
		proposta.setInstituicoes(Arrays.asList(pies_1));
		proposta.setInstituicoesRemovidas(Arrays.asList(pies_2));

		ProgramaInstituicaoEnsino pies1 = new ProgramaInstituicaoEnsino(1);
		pies1.setInstituicaoEnsino(pies_1.getInstituicao());
		
		ProgramaInstituicaoEnsino pies2 = new ProgramaInstituicaoEnsino(1);
		pies2.setInstituicaoEnsino(pies_2.getInstituicao());
		
		when(daoProgramaIes.findByPrograma(proposta.getPrograma().getId())).thenReturn(Arrays.asList(pies1,pies2));
		
		processador.cadastrar(proposta);
	}
}
