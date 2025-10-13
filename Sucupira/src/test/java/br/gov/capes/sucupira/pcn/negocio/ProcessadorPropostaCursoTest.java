package br.gov.capes.sucupira.pcn.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;

/**
 * 
 * Responsável por testar as regras de négocios aplicadas sobre o cadastro de proposta de novo programa/curso
 *  
 *  Regras testadas
	1 - Item nulo
	2 - Item obrigatorios não preenchido (grau acadêmico, historico)
	3 - proposta de nível já existente
	4 - proposta de níveis em modalidades diferentes
	5 - CONDICIONAIS
		5.1 - área de conhecimento INTERDISCIPLINAR
		5.2 - PROGRAMA NOVO
			5.2.1 - nome do programa vazio
			5.2.2 - nome contendo palavras-chave
		5.3 - HISTORICO DO CURSO
			5.3.1 - nível do curso associado diferente do nível ou modalidade da proposta
			5.3.2 - curso(s) associado(s) não informado(s)
			5.3.3 - curso(s) associado(s) não pertencentes a mesma instituição da proposta
			5.3.4 - curso já associado
			5.3.5 - DESMEMBRAMENTO
				5.3.5.1 - mais de um curso informado
			5.3.6 - FUSÃO
				5.3.6.1 - menos de 2 cursos informados
		5.4 - CURSO NOVO
			5.4.1 - nome do programa preenchido
 * 
 * @author taekob
 *
 */
public class ProcessadorPropostaCursoTest extends AbstractSucupiraTeste {

	@InjectMocks
	ProcessadorPropostaCurso processador;
	
	@Mock
	PropostaProgramaDao dao;
	
	@Mock
	PropostaInstituicaoEnsinoDao daoPropostaIes;
	
	@Mock
	ProgramaInstituicaoEnsinoDao daoProgramaIes;
	
	@Mock
	CursoDao daoCurso;
	
	@Override
	public void inicializaProcessador() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void inicializaDao() {

		PropostaPrograma propostaPrograma = getPropostaPrograma();
		
		PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
		propostaIes.setId(1);
		propostaIes.setPrincipal(true);
		propostaIes.setProposta(propostaPrograma);
		propostaIes.setInstituicao(new InstituicaoEnsino(1));
		
		PropostaCurso propostaCurso = getPropostaCurso(1);
		
		List<PropostaCurso> listaPropostaCurso = new ArrayList<PropostaCurso>();
		listaPropostaCurso.add(propostaCurso);
		
		AssociacaoCurso associacao = getAssociacaoCurso(1);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		when(daoPropostaIes.findPrincipalByProposta(propostaPrograma.getId())).thenReturn(propostaIes);
		
		Map<Curso,ProgramaInstituicaoEnsino> mapaCursoIes = new HashMap<>();
		mapaCursoIes.put(associacao.getCurso(), programaIes);
		
		List<Long> idsCursos = Arrays.asList(associacao.getCurso().getId());
		when(daoProgramaIes.findByCursos(idsCursos)).thenReturn(mapaCursoIes);
		
		List<Curso> cursoGrau = new ArrayList<>();
		cursoGrau.add(associacao.getCurso());
		when(daoCurso.findById(idsCursos)).thenReturn(cursoGrau);
		
	}
	
	private PropostaPrograma getPropostaPrograma(){
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setNomePrograma("TESTE");
		proposta.setModalidadeEnsino(new ModalidadeEnsino(1l));
		
		return proposta;
	}

	private PropostaCurso getPropostaCurso(long id) {
		PropostaCurso propostaCurso = new PropostaCurso();
		propostaCurso.setId(id);
		propostaCurso.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO, GrauAcademico.getDescricao(GrauAcademico.MESTRADO_ACADEMICO)));
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.NOVA_PROPOSTA);
		return propostaCurso;
	}
	
	private AssociacaoCurso getAssociacaoCurso(long id){
		AssociacaoCurso associacao = new AssociacaoCurso();
		associacao.setId(id);
		Curso curso = new Curso(1);
		curso.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO, GrauAcademico.getDescricao(GrauAcademico.MESTRADO_ACADEMICO)));
		associacao.setCurso(curso);
		
		return associacao;
	}
	
	@Test
	public final void cadastro_propostaProgramaNula_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Proposta de Programa não informada."));
		
		processador.cadastrar(null);
	}
	
	@Test
	public final void cadastro_propostaProgramaNovoNomeVazio_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Nome do programa não informado."));
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaProgramaNovoNomeContendoPalavraPrograma_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
				+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
				+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'."));
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setNomePrograma("Programa Teste");
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaProgramaNovoNomeContendoPalavraMestrado_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
				+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
				+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'."));
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setNomePrograma("Mestrado Teste");
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaProgramaNovoNomeContendoPalavraDoutorado_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
				+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
				+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'."));
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setNomePrograma("Doutorado Teste");
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaProgramaNovoNomeContendoPalavraPosGraduacao_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
				+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
				+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'."));
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setNomePrograma("Pós-Graduação Teste");
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoNovoNomePreenchido_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Propostas que representem um novo curso em um programa existente deverão utilizar o nome do programa como nome da proposta."));
		
		PropostaPrograma proposta = new PropostaPrograma(1);
		proposta.setPrograma(new Programa(1));
		proposta.setNomePrograma("Teste");
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoDadosObrigatoriosNaoPreenchido_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios não preenchidos."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setGrauAcademico(new GrauAcademico());
		propostaCurso.setTipoHistorico(0);
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoNivelJaExistente_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível inserir dois cursos de mesmo grau acadêmico."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		proposta.setPropostasCurso(Arrays.asList(getPropostaCurso(0),getPropostaCurso(1)));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoNivelEmModalidadeDiferente_exception() throws NegocioException, DAOException {
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		
		PropostaCurso pc = getPropostaCurso(1);
		propostaCurso.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL, GrauAcademico.getDescricao(GrauAcademico.MESTRADO_PROFISSIONAL)));
		proposta.setPropostasCurso(Arrays.asList(propostaCurso, pc));
		
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível inserir este curso de grau acadêmico " + pc.getGrauAcademico().getDenominacao() + 
				" pois já foi inserido um curso do grau " + propostaCurso.getGrauAcademico().getDenominacao() + "."));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_areaConhecimentoInterdisciplinar_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível selecionar a área INTERDISCIPLINAR para ser associada a proposta, " +
				"por favor escolha uma câmara interna desta área."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		proposta.setAreaAvaliacaoSubmissao(new AreaAvaliacao(45));
		proposta.setAreaConhecimentoSubmissao(new AreaConhecimento(AreaConhecimento.ID_AREA_CONHECIMENTO_INTERDISCIPLINAR));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoFusaoSemCursoAssociado_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário associar ao menos dois programas (da mesma Instituição) para criar uma proposta de 'Fusão de Curso existente'."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.FUSAO_CURSO);
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoDesmembramentoSemCursoAssociado_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Para criar uma proposta de 'Desmembramento de Curso existente' indique 1 programa."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.DESMEMBRAMENTO_CURSO);
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoFusaoOuDesmembramentoAssociadoCursoOutraInstituicao_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível inserir um programa que não pertença à Instituição de ensino da proposta."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.DESMEMBRAMENTO_CURSO);
		
		AssociacaoCurso associacao = getAssociacaoCurso(0);
		propostaCurso.setAssociacoesCurso(Arrays.asList(associacao));
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(2);
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino(2));
		
		Map<Curso,ProgramaInstituicaoEnsino> mapaCursoIes = new HashMap<>();
		mapaCursoIes.put(associacao.getCurso(), programaIes);
		when(daoProgramaIes.findByCursos(Arrays.asList(associacao.getCurso().getId()))).thenReturn(mapaCursoIes);
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoFusaoAssociadoCursoNivelDiferenteNivelPropostaCurso_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Para criar uma proposta de curso novo a partir da 'Fusão de Curso existente', " +
				"a proposta deverá ter o(s) mesmo(s) nível(is) e a(s) mesma(s) modalidade(s) dos programas selecionados."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.FUSAO_CURSO);
		
		AssociacaoCurso associacao1 = getAssociacaoCurso(0);
		associacao1.getCurso().setId(2);
		associacao1.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		
		AssociacaoCurso associacao2 = getAssociacaoCurso(0);
		propostaCurso.setAssociacoesCurso(Arrays.asList(associacao1, associacao2));
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		List<Curso> cursoGrau = new ArrayList<>();
		cursoGrau.add(associacao1.getCurso());
		cursoGrau.add(associacao2.getCurso());
		
		when(daoCurso.findById(Arrays.asList(associacao1.getCurso().getId(), associacao2.getCurso().getId()))).thenReturn(cursoGrau);
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoDesmembramentoAssociadoCursoNivelDiferenteNivelPropostaCurso_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Para criar uma proposta de curso novo, é necessário clicar em 'Inserir Curso' " +
				"antes de adicionar o 2º nível do programa selecionado."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.DESMEMBRAMENTO_CURSO);
		
		AssociacaoCurso associacao1 = getAssociacaoCurso(0);
		associacao1.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		
		propostaCurso.setAssociacoesCurso(Arrays.asList(associacao1));
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		List<Curso> cursoGrau = new ArrayList<>();
		cursoGrau.add(associacao1.getCurso());
		
		when(daoCurso.findById(Arrays.asList(associacao1.getCurso().getId()))).thenReturn(cursoGrau);
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoFusaoCursoJaAssociado_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("O desmembramento ou fusão já foi associada ao curso informado."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.FUSAO_CURSO);
		
		propostaCurso.setAssociacoesCurso(Arrays.asList(getAssociacaoCurso(0),getAssociacaoCurso(0)));
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		List<Long> idsCursos = Arrays.asList(getAssociacaoCurso(0).getCurso().getId(),getAssociacaoCurso(0).getCurso().getId());
		List<Curso> cursos = Arrays.asList(getAssociacaoCurso(0).getCurso());
		when(daoCurso.findById(idsCursos)).thenReturn(cursos);
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoDesmembramentoMaisUmCursoAssociado_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Para criar uma proposta de 'Desmembramento de Curso existente' indique apenas 1 programa."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.DESMEMBRAMENTO_CURSO);
		
		AssociacaoCurso associacao1 = getAssociacaoCurso(0);
		AssociacaoCurso associacao2 = getAssociacaoCurso(0);
		associacao2.getCurso().setId(2);
		
		propostaCurso.setAssociacoesCurso(Arrays.asList(associacao1,associacao2));
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		processador.cadastrar(proposta);
	}
	
	@Test
	public final void cadastro_propostaCursoHistoricoFusaoMenosDoisCursosAssociados_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário associar ao menos dois programas (da mesma Instituição) para criar uma proposta de 'Fusão de Curso existente'."));
		
		PropostaPrograma proposta = getPropostaPrograma();
		PropostaCurso propostaCurso = getPropostaCurso(0);
		propostaCurso.setTipoHistorico(TipoHistoricoCurso.FUSAO_CURSO);
		
		AssociacaoCurso associacao1 = getAssociacaoCurso(0);
		
		propostaCurso.setAssociacoesCurso(Arrays.asList(associacao1));
		
		proposta.setPropostasCurso(Arrays.asList(propostaCurso));
		
		processador.cadastrar(proposta);
	}
}
