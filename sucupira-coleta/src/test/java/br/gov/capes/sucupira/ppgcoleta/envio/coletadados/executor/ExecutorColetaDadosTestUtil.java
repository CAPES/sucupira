package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RacaCor;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRegimeTrabalho;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.corporativo.dominio.TipoVinculo;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;

/**
 * Classe utilitária para os casos de testes relacionados aos executores de coleta de dados 
 * @author Jusabe Samuel
 */
class ExecutorColetaDadosTestUtil {

	/**
	 * Cria uma {@link PessoaFisica} com dados aleatórios
	 * @return
	 */
	static PessoaFisica buildPessoaFisica(){
		PessoaFisica pessoaFisica = new PessoaFisica();
		
		pessoaFisica.setId(1);
		pessoaFisica.setNmPessoa("pessoa fisica x");
		pessoaFisica.setTpGenero("X");
		pessoaFisica.setDtNascimento(CalendarUtil.criarData(1, 1, 1900));
		pessoaFisica.setPais(new Pais(31));
		pessoaFisica.getPais().setNmPais("Brasil");
		pessoaFisica.setRacaCor(new RacaCor());
		pessoaFisica.getRacaCor().setId(1);
		pessoaFisica.getRacaCor().setNome("raca x");
		
		return pessoaFisica;
	}
	
	/**
	 * Cria uma {@link PessoaJuridica} com dados aleatórios
	 * @return
	 */
	static PessoaJuridica buildPessoaJuridica(){
		PessoaJuridica pessoaJuridica = new PessoaJuridica();
		
		pessoaJuridica.setId(1);
		pessoaJuridica.setNmPessoa("pessoa juridica x");
		pessoaJuridica.setPais(new Pais(31));
		pessoaJuridica.getPais().setNmPais("Brasil");
		
		pessoaJuridica.setCsStatusJuridico(TipoStatusJuridico.FEDERAL.getId());

		pessoaJuridica.setCnaeClasse(new CNAEClasse());
		pessoaJuridica.getCnaeClasse().setId(8);
		pessoaJuridica.getCnaeClasse().setNmClasseCNAE("classe 2");

		pessoaJuridica.setCnaeSubClasse(new CNAESubClasse());
		pessoaJuridica.getCnaeSubClasse().setId(3);
		pessoaJuridica.getCnaeSubClasse().setNmSubClasseCNAE("classe 1");
		
		pessoaJuridica.setNaturezaJuridica(new NaturezaJuridica());
		pessoaJuridica.getNaturezaJuridica().setId(9);
		pessoaJuridica.getNaturezaJuridica().setNmNaturezaJuridica("nome natureza");

		pessoaJuridica.getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
		pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica().setId(88);
		pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica().setNmTipoNaturezaJuridica("nome tipo");
		
		pessoaJuridica.setNmFantasiaPessoaJuridica("nome fantasia");
		
		return pessoaJuridica;
	}
	
	/**
	 * Cria uma instituicao de ensino com dados aleatórios
	 * @return
	 */
	static InstituicaoEnsino buildInstituicaoEnsino(){
		InstituicaoEnsino ies = new InstituicaoEnsino();
		ies.setId(4344);
		ies.setSgInstituicaoEnsino("sigla ies");
		ies.setCdInstituicaoCapes("codigo capes");
		ies.setCdInstituicaoEnsino("codigo ies");
		ies.setNmPessoa("ies qualquer");
		ies.setPais(new Pais(45));
		ies.getPais().setNmPais("Hungria");
		return ies;
	}
	
	/**
	 * Cria um {@link PapelPessoa} com dados aleatórios
	 * @return
	 */
	static PapelPessoa builPapelPessoa(){
		PapelPessoa papel = new PapelPessoa(34);
		papel.setTipoPapel(new TipoPapelPessoa(77));
		papel.getTipoPapel().setDescricao("descrição papel");
		return papel;
	}
	
	/**
	 * Cria um {@link IdentificadorRegistrado} com dados aleatórios
	 * @return
	 */
	static IdentificadorRegistrado buildIdentificadorRegistrado() {
		IdentificadorRegistrado ident = new IdentificadorRegistrado();
		ident.setNumeroIdentificadorRegistrado("xxx_xxxx_xxx-xx");
		
		ident.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
		ident.getTipoIdentificadorRegistrado().setId(3);
		ident.getTipoIdentificadorRegistrado().setDsTipoIdentificador("tipo_x");
		
		ident.setPaisExpedidor(new Pais());
		ident.setPaisExpedidor(new Pais());
		ident.getPaisExpedidor().setId(32);
		ident.getPaisExpedidor().setNmPais("Angola");
		
		return ident;
	}
	
	/**
	 * Cria um título pessoa com dados aleatórios
	 * @return
	 */
	static TituloPessoaFisica buildTituloPessoaFisica(){
		TituloPessoaFisica titulo = new TituloPessoaFisica(); 
		titulo.setId(33);
		
		titulo.setGrauAcademico(new GrauAcademico(45));
		titulo.getGrauAcademico().setNome("grau ale");
		titulo.setDataInicioTitulo(new Date());
		titulo.setDataFimTitulo(new Date());
		
		titulo.setAreaConhecimento(new AreaConhecimento());
		titulo.getAreaConhecimento().setId(89);
		titulo.getAreaConhecimento().setCodigo("cddigo");
		titulo.getAreaConhecimento().setNome("area a");
		
		titulo.setInstituicaoEnsino(buildInstituicaoEnsino());
		
		return titulo;
	}

	/**
	 * Cria uma {@link NomeAbnt} com dados aleatórios
	 * @return
	 */
	static NomeAbnt buildNomeAbnt() {
		NomeAbnt nomeAbnt = new NomeAbnt();
		nomeAbnt.setNmAbreviadoAbnt("nome_abreviado");
		return nomeAbnt;
	}
	
	/**
	 * Cria uma {@link SicaBolsa} com dados aleatórios
	 * @return
	 */
	static SicaBolsa buildSicaBolsa(){
		SicaBolsa sica = new SicaBolsa();
		sica.setCategoria("b2");
		return sica;
	}

	/**
	 * Cria um {@link VinculoEmprego} com dados aleatórios
	 * @return
	 */
	static VinculoEmprego buildVinculoEmprego() {
		VinculoEmprego vinculo = new VinculoEmprego();
		
		vinculo.setId(45);
		vinculo.setDataInicio(new Date());
		vinculo.setDataFim(new Date());
		vinculo.setTipoVinculo(TipoVinculo.TEMPORARIO.getId());
		vinculo.setTipoRegimeTrabalho(TipoRegimeTrabalho.INTEGRAL.getId());
		vinculo.setCargaHorariaSemanal("99");

		return vinculo;
	}
	
	/**
	 * Cria o mapa de @{@link RelacionamentoPessoa} com {@link Docente} com dados aleatórios
	 * @return
	 */
	static Map<RelacionamentoPessoa, Docente> buildMapaDocente() {
		Map<RelacionamentoPessoa, Docente> mapaDocente = new HashMap<>();
		RelacionamentoPessoa rel = new RelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DOCENCIA+1);
		rel.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DOCENCIA));
		mapaDocente.put(rel, new Docente(TipoRelacionamentoPessoa.TIPO_DOCENCIA+2));
		return mapaDocente;
	}
	
	/**
	 * Cria o mapa de @{@link RelacionamentoPessoa} com {@link ParticipanteProgramaIes} com dados aleatórios
	 * @return
	 */
	static Map<RelacionamentoPessoa, ParticipanteProgramaIes> buildMapaParticipante() {
		Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante = new HashMap<>();
		RelacionamentoPessoa rel = new RelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO+1);
		rel.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO));
		mapaParticipante.put(rel, new ParticipanteProgramaIes(TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO+2));
		return mapaParticipante;
	}

	static Map<RelacionamentoPessoa, PosDoc> buildMapaPosDoc() {
		Map<RelacionamentoPessoa, PosDoc> mapaPosDoc = new HashMap<>();

		RelacionamentoPessoa relacionamentoPessoa = new RelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC+1);
		relacionamentoPessoa.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC));
		mapaPosDoc.put(relacionamentoPessoa, new PosDoc(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC+2));

		return mapaPosDoc;
	}
	
	/**
	 * Cria um mapa o de @{@link RelacionamentoPessoa} com {@link Discente} com dados aleatórios
	 * @return
	 */
	static Map<Pessoa, List<Discente>> buildMapaDiscente() {
		Map<Pessoa, List<Discente>> mapaDiscente = new HashMap<>();
		Pessoa pDiscente = new PessoaFisica(1);
		List<Discente> discentes = new ArrayList<>();

		Discente aux = new Discente(TipoRelacionamentoPessoa.TIPO_DISCENCIA+2);
		aux.setGrauAcademico(new GrauAcademico());
		aux.getGrauAcademico().setId(GrauAcademico.MESTRADO_ACADEMICO);

		discentes.add(aux);
		mapaDiscente.put(pDiscente, discentes);
		return mapaDiscente;
	}
	
}
