package br.gov.capes.sucupira.ppgcoleta.envio.comum;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PessoaCategoriaPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaHelper;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Informações de contexto para o envio do coleta
 * @author Jusabe Samuel
 */
public class InformacoesContextoEnvioColeta {

	@Inject
	private ColetaHelper coletaHelper;
	
	/** Indica o programa que está sendo realizado o envio/verificação */
	private ProgramaInstituicaoEnsino programaIes;
	
	/** Indica o calendário atual do coleta */
	private CalendarioEvento calendario;
	
	/** Indica o coordenador que efetuou o envio do coleta */
	private CoordenadorPrograma coordenador;
	
	/**
	 * Indica os identificadores de todas as pessoas de um programa
	 */
	private Map<Pessoa, IdentificadorRegistrado> identificadoresPessoa;
	
	/**
	 * Indica os títulos de todas as pessoas de um programa
	 */
	private Map<Pessoa, TituloPessoaFisica> titulosPessoa;
	
	/**
	 * Indica as abreviaturas de todas as pessoas de um programa
	 */
	private Map<Pessoa, NomeAbnt> abreviaturasPessoa;
	
	/**
	 * Indica os emails de todas as pessoas de um programa
	 */
	private Map<Pessoa, String> emailsPessoa;
	
	/**
	 * Indica as datas vigentes de uma pessoa no programa
	 */
	private Map<Pessoa, List<Pair<Date, Date>>> datasPessoaPrograma;
	
	/**
	 * Indica a carga horária de uma pessoa
	 */
	private Map<Pessoa, Long> cargaHorariaPessoa;
	
	/**
	 * Indica o vínculo atual de cada relacionamento
	 */
	private Map<RelacionamentoPessoa, VinculoEmprego> vinculosRelacionamento;
	
	/**
	 * Indica as datas vigentes de um relacionamento no programa
	 */
	private Map<RelacionamentoPessoa, List<Pair<Date, Date>>> datasRelacionamentoPrograma;
	
	/**
	 * Indica as áreas de concentração relacionadas ao programa
	 * A chave é o ID da areaConcentracaoPrograma
	 */
	private Map<Long, ProgramaInstituicaoEnsino> iesPrograma;
	
	/**
	 * Indica os relacionamentos de todas as pessoas de um programa
	 * A chave é o ID do relacionamento.
	 */
	private Map<Long, RelacionamentoPessoa> relacionamentosPessoa;
	
	/**
	 * Indica todos os docentes do programa
	 * A chave é o ID do relacionamento pessoa
	 */
	private Map<Long, Docente> docentesPrograma;
	

	/**
	 * Pessoas e seus respectivos discentes
	 */
	private Map<Pessoa, List<Discente>> pessoasDiscente;
	
	/**
	 * Relacionamento e seu respectivo docente
	 */
	private Map<RelacionamentoPessoa, Docente> relacionamentoDocente;
	
	/**
	 * Indica os Afastamentos de um Docente
	 */
	private Map<Docente, List<DocenteAfastamento>> afastamentosDocente;
	

	/**
	 * Indica os Afastamentos de um Discente
	 */
	private Map<Discente, List<DiscenteAfastamento>> afastamentosDiscente;

	
	/**
	 * Indica o vínculo atual de cada docente
	 */
	private Map<RelacionamentoPessoa, VinculoEmprego> vinculosDocente;
	
	/**
	 * O docente e suas respectivas categorias
	 */
	private Map<Docente, List<DocenteRelacionamentoCategoria>> categoriasDocente;

    /**
     * Associações do docente com projetos minter dinter
     */
    private Map<Docente, List<AssociacaoDocenteMinterDinter>> associacoesDocenteMinterDinter;
	
	/**
	 * Trabalho de Conclusao e as produções associadas
	 * A chave é o ID do Trabalho de Conclusao
	 */
	private Map<Long, List<TrabalhoConclusaoProducao>> trabalhoConclusaoProducao;
	
	/**
	 * Relacionamento e seu respectivo participante externo
	 */
	private Map<RelacionamentoPessoa, ParticipanteProgramaIes> relacionamentoParticipanteExterno;
	
	/**
	 * Financiadores de um trabalho de conclusão
	 */
	private Map<TrabalhoConclusao, HashSet<TrabalhoConclusaoFinanciador>> financiadoresTrabalho;
	
	/**
	 * Docente se seu respectivo quantitativo
	 * A chave é o ID do docente
	 */
	private Map<Long, QuantitativoDocente> quantitativoDocente;
	
	/**
	 * A pessoa e sua referica SicaBolsa
	 */
	private Map<Pessoa, SicaBolsa> pessoaSicaBolsa;
	
	/**
	 * Indica as datas vigentes de um discente no programa
	 */
	private Map<Discente, List<Pair<Date, Date>>> datasDiscentePrograma;
	
	/**
	 * Indica as datas vigentes de um docente no programa
	 */
	private Map<Docente, List<Pair<Date, Date>>> datasDocentePrograma;
	
	/**
	 * Indica as datas vigentes de um participante externo no programa
	 */
	private Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> datasParticipantePrograma;

	private Map<PosDoc, List<Pair<Date, Date>>> datasPosDocPrograma;
	
	/**
	 * Indica as orientações de um discente
	 */
	private Map<Discente, List<Orientacao>> orientacoes;
	
	/**
	 * Indica o trabalho de conclusão do discente
	 */
	private Map<Discente, TrabalhoConclusao> trabalhosConclusao;
	
	/**
	 * Indica os membros de um projeto de pesqusa
	 */
	private Map<ProjetoPesquisa, List<MembroProjeto>> membrosProjeto;
	
	/**
	 * Indica os financiadores de um projeto de pesquisa
	 */
	private Map<ProjetoPesquisa, List<FinanciadorProjeto>> financiadoresProjeto;
	
	/**
	 * Indica a situação inicial do projeto
	 */
	private Map<ProjetoPesquisa, HistoricoProjetoPesquisa> situacaoInicialProjeto;
	
	/**
	 * Banca examinadora de um trabalhode de conclusão
	 */
	private Map<TrabalhoConclusao, HashSet<BancaExaminadora>> bancaExaminadora;
	
	/**
	 * Tipos de participação do respectivo participante externo
	 */
	private Map<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>> tiposParticipacaoParticipante;
	
	/**
	 * Orientações do discente
	 */
	private Map<Discente, List<Orientacao>> orientacaoDiscente;
	
	/**
	 * Bolsas do discente
	 * A chave é o numero do identificador registrado
	 */
	private Map<String, DadosBolsaDTO> bolsaDiscente;
	
	/**
	 * Mapa para indicar se o participante possui atividade ou não no ano do calendário
	 */
	private Map<ParticipanteProgramaIes, Boolean> atividadeParticipante;
	
	/**
	 * Lista de Programa Instituicao de Ensino do programa
	 */
	List<ProgramaInstituicaoEnsino> listaProgramaIes;
	
	/** Email do coordenador que irá enviar o coleta */
	private String emailCoordenador;
	
	/** Email do usuário que irá enviar o coleta */
	private String loginUsuario;
	
	/** Indica o usuário logado. */
	private UsuarioSucupira usuario;
	
	/** Indica elemento da fila de processamento */
	private FilaProcessamento filaProcessamento;
	
	private List<InstituicaoEnsino> instituicoesParticipantes;

	private Map<RelacionamentoPessoa, PosDoc> relacionamentoPosDoc;

    private Map<RelacionamentoPessoa, Egresso> relacionamentoEgresso;
    
    /**
     * Associações do docente com motivos de afastamento.
     */
    private Map<Docente, List<MotivoAfastamento>> motivosAfastamentos;
	
	public InformacoesContextoEnvioColeta(){
		programaIes = new ProgramaInstituicaoEnsino();
	}
	
	/**
	 * Retorna se o participante externo possui atividade no ano do calendário
	 * @param participante
	 * @return
	 */
	public boolean isPossuiAtividade(ParticipanteProgramaIes participante) {
		Boolean possuiParticipacao = atividadeParticipante.get(participante);
		return possuiParticipacao != null && possuiParticipacao;
	}
	
	/**
	 * Método que verifica se o participante externo possui uma participação de pós-doutorado.
	 */
	public boolean isPosDoc(ParticipanteProgramaIes participante){
		List<TipoParticipacaoParticipanteExterno> tiposParticipacao = tiposParticipacaoParticipante.get(participante);
		
		for(TipoParticipacaoParticipanteExterno tppe: tiposParticipacao){
			if(tppe.getTipoParticipacao().getId()==TipoParticipacao.POS_DOC)
				return true;
		}
		
		return false;
	}
	
	/**
	 * Indica se uma Entida está ativa na data referida
	 * 
	 * @param relacionamento
	 * @param data
	 * @return
	 */
	public boolean isEntidadeAtiva(RelacionamentoPessoa relacionamento, Date data){
		
		if(datasRelacionamentoPrograma != null && ValidatorUtil.isNotEmpty(datasRelacionamentoPrograma.get(relacionamento))){
			
			List<Pair<Date, Date>> dataNoPrograma = datasRelacionamentoPrograma.get(relacionamento);
			for(Pair<Date, Date> pair : dataNoPrograma) {
				if(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(data, pair)){
					return true;
				}
			}
			
		}
		
		return false;
	}
	
	/**
	 * Verifica se a entidade está ativa no ano informado
	 * @param relacionamento
	 * @param anoBase
	 * @return
	 */
	public boolean isEntidadeAtiva(RelacionamentoPessoa relacionamento, int anoBase){
		
		if(datasRelacionamentoPrograma != null && ValidatorUtil.isNotEmpty(datasRelacionamentoPrograma.get(relacionamento))){
			
			List<Pair<Date, Date>> dataNoPrograma = datasRelacionamentoPrograma.get(relacionamento);
			for(Pair<Date, Date> pair : dataNoPrograma) {
				if(PeriodoUtil.isAnoContidoPeriodo(anoBase, pair)){
					return true;
				}
			}
			
		}
		
		return false;
	}
	
	/**
	 * Indica se uma pessoa está ativa no programa na referida data
	 * @param pessoa
	 * @param data
	 * @return
	 */
	public boolean isEntidadeAtiva(Pessoa pessoa, Date data){
		
		if(datasPessoaPrograma != null && ValidatorUtil.isNotEmpty(datasPessoaPrograma.get(pessoa))){
			
			List<Pair<Date, Date>> dataNoPrograma = datasPessoaPrograma.get(pessoa);
			for(Pair<Date, Date> pair : dataNoPrograma) {
				if(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(data, pair)){
					return true;
				}
			}	
			
		}
		
		return false;
	}
	
	/**
	 * Indica se uma pessoa está ativa no programa no ano passado
	 * @param pessoa
	 * @param anoBase
	 * @return
	 */
	public boolean isEntidadeAtiva(Pessoa pessoa, int anoBase){
		
		if(datasPessoaPrograma != null && ValidatorUtil.isNotEmpty(datasPessoaPrograma.get(pessoa))){
			
			List<Pair<Date, Date>> dataNoPrograma = datasPessoaPrograma.get(pessoa);
			for(Pair<Date, Date> pair : dataNoPrograma) {
				if(PeriodoUtil.isAnoContidoPeriodo(anoBase, pair)){
					return true;
				}
			}		
			
		}
		
		return false;
	}
	
	public boolean isEntidadeAtiva(PessoaCategoriaPrograma pessoaCategoriaPrograma, Date data) {
		if(ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getDiscente())){
			return isDiscenteAtivo(pessoaCategoriaPrograma.getDiscente(), data, data);
		}else if(ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getDocente())){
			return isDocenteAtivo(pessoaCategoriaPrograma.getDocente(), data);
		}else if(ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getPartExterno())){
			return isParticipanteExternoAtivo(pessoaCategoriaPrograma.getPartExterno(), data);
		} else if (ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getPosDoc())) {
            return isPosDocAtivo(pessoaCategoriaPrograma.getPosDoc(), data);
        } else if (ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getEgresso())) {
		   return true;
        }

		
		return false;
	}

	public boolean isPosDocAtivo(PosDoc posDoc, Date data) {
		if(datasPosDocPrograma != null && ValidatorUtil.isNotEmpty(datasPosDocPrograma.get(posDoc))){
			Date dataAtual = new Date();
			List<Pair<Date, Date>> datas = datasPosDocPrograma.get(posDoc);
			for(Pair<Date, Date> par : datas){
				if(CalendarUtil.isContidoPeriodo(data, par.getFirst(), par.getSecond() != null ? par.getSecond() : dataAtual)){
					return true;
				}
			}
		}
		return false;
	}
	
	public boolean isParticipanteExternoAtivo(ParticipanteProgramaIes partExterno, Date data) {
		if(datasParticipantePrograma != null && ValidatorUtil.isNotEmpty(datasParticipantePrograma.get(partExterno))){
			Date dataAtual = new Date();
			List<Pair<Date, Date>> datas = datasParticipantePrograma.get(partExterno);
			for(Pair<Date, Date> par : datas){
				if(CalendarUtil.isContidoPeriodo(data, par.getFirst(), par.getSecond() != null ? par.getSecond() : dataAtual)){
					return true;
				}
			}
		}
		return false;
	}

	public boolean isDocenteAtivo(Docente docente, Date data) {
		if(datasDocentePrograma != null && ValidatorUtil.isNotEmpty(datasDocentePrograma.get(docente))){
			Date dataAtual = new Date();
			List<Pair<Date, Date>> datas = datasDocentePrograma.get(docente);
			for(Pair<Date, Date> par : datas){
				if(CalendarUtil.isContidoPeriodo(data, par.getFirst(), par.getSecond() != null ? par.getSecond() : dataAtual)){
					return true;
				}
			}
		}
		return false;
	}

	public boolean isEntidadeAtiva(PessoaCategoriaPrograma pessoaCategoriaPrograma, Date dataInicio, Date dataFim){
		if(ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getDiscente())){
			return isDiscenteAtivo(pessoaCategoriaPrograma.getDiscente(), dataInicio, dataFim);
		}else if(ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getDocente())){
			return isDocenteAtivo(pessoaCategoriaPrograma.getDocente(), dataInicio, dataFim);
		}else if(ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getPartExterno())){
			return isParticipanteExternoAtivo(pessoaCategoriaPrograma.getPartExterno(), dataInicio, dataFim);
		} else if (ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getPosDoc()))
			return isPosDocAtivo(pessoaCategoriaPrograma.getPosDoc(), dataInicio, dataFim);
        else if (ValidatorUtil.isNotEmpty(pessoaCategoriaPrograma.getEgresso()))
            return true;
		
		return false;
	}

	public boolean isPosDocAtivo(PosDoc posDoc, Date dataInicio, Date dataFim) {
		if(datasPosDocPrograma != null && ValidatorUtil.isNotEmpty(datasPosDocPrograma.get(posDoc))){
			List<Pair<Date, Date>> datas = datasPosDocPrograma.get(posDoc);
			return PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, dataFim);
		}
		return false;
	}
	
	public boolean isParticipanteExternoAtivo(ParticipanteProgramaIes partExterno, Date dataInicio, Date dataFim) {
		if(datasParticipantePrograma != null && ValidatorUtil.isNotEmpty(datasParticipantePrograma.get(partExterno))){
			List<Pair<Date, Date>> datas = datasParticipantePrograma.get(partExterno);
			return PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, dataFim);
		}
		return false;
	}

	public boolean isDocenteAtivo(Docente docente, Date dataInicio, Date dataFim) {
		if(datasDocentePrograma != null && ValidatorUtil.isNotEmpty(datasDocentePrograma.get(docente))){
			List<Pair<Date, Date>> datas = datasDocentePrograma.get(docente);
			return PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, dataFim);
		}
		return false;
	}

	public boolean isDiscenteAtivo(Discente discente, Date dataInicio, Date dataFim) {
		return coletaHelper.isPeriodoContidoVigenciaPrograma(discente, dataInicio, dataFim);
	}
	
	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public Map<Long, RelacionamentoPessoa> getRelacionamentosPessoa() {
		return relacionamentosPessoa;
	}

	public void setRelacionamentosPessoa(
			Map<Long, RelacionamentoPessoa> relacionamentosPessoa) {
		this.relacionamentosPessoa = relacionamentosPessoa;
	}

	public Map<Pessoa, IdentificadorRegistrado> getIdentificadoresPessoa() {
		return identificadoresPessoa;
	}

	public void setIdentificadoresPessoa(
			Map<Pessoa, IdentificadorRegistrado> identificadoresPessoa) {
		this.identificadoresPessoa = identificadoresPessoa;
	}

	public Map<Pessoa, TituloPessoaFisica> getTitulosPessoa() {
		return titulosPessoa;
	}

	public void setTitulosPessoa(Map<Pessoa, TituloPessoaFisica> titulosPessoa) {
		this.titulosPessoa = titulosPessoa;
	}

	public Map<Pessoa, NomeAbnt> getAbreviaturasPessoa() {
		return abreviaturasPessoa;
	}

	public void setAbreviaturasPessoa(Map<Pessoa, NomeAbnt> abreviaturasPessoa) {
		this.abreviaturasPessoa = abreviaturasPessoa;
	}

	public Map<Pessoa, String> getEmailsPessoa() {
		return emailsPessoa;
	}

	public void setEmailsPessoa(Map<Pessoa, String> emailsPessoa) {
		this.emailsPessoa = emailsPessoa;
	}
	
	public Map<Long, Docente> getDocentesPrograma() {
		return docentesPrograma;
	}

	public void setDocentesPrograma(Map<Long, Docente> docentesPrograma) {
		this.docentesPrograma = docentesPrograma;
	}

	public UsuarioSucupira getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioSucupira usuario) {
		this.usuario = usuario;
	}

	public FilaProcessamento getFilaProcessamento() {
		return filaProcessamento;
	}

	public void setFilaProcessamento(FilaProcessamento filaProcessamento) {
		this.filaProcessamento = filaProcessamento;
	}
	
	public Map<Long, ProgramaInstituicaoEnsino> getIesPrograma() {
		return iesPrograma;
	}

	public void setIesPrograma(Map<Long, ProgramaInstituicaoEnsino> iesPrograma) {
		this.iesPrograma = iesPrograma;
	}

	public String getEmailCoordenador() {
		return emailCoordenador;
	}

	public void setEmailCoordenador(String emailCoordenador) {
		this.emailCoordenador = emailCoordenador;
	}

	public String getLoginUsuario() {
		return loginUsuario;
	}

	public void setLoginUsuario(String loginUsuario) {
		this.loginUsuario = loginUsuario;
	}

	public CoordenadorPrograma getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(CoordenadorPrograma coordenador) {
		this.coordenador = coordenador;
	}

	public Map<Discente, List<Orientacao>> getOrientacaoDiscente() {
		return orientacaoDiscente;
	}

	public void setOrientacaoDiscente(
			Map<Discente, List<Orientacao>> orientacaoDiscente) {
		this.orientacaoDiscente = orientacaoDiscente;
	}

	public Map<String, DadosBolsaDTO> getBolsaDiscente() {
		return bolsaDiscente;
	}

	public void setBolsaDiscente(
			Map<String, DadosBolsaDTO> bolsaDiscente) {
		this.bolsaDiscente = bolsaDiscente;
	}

	public Map<RelacionamentoPessoa, Docente> getRelacionamentoDocente() {
		return relacionamentoDocente;
	}

	public void setRelacionamentoDocente(Map<RelacionamentoPessoa, Docente> relacionamentoDocente) {
		this.relacionamentoDocente = relacionamentoDocente;
	}

	public Map<RelacionamentoPessoa, ParticipanteProgramaIes> getRelacionamentoParticipanteExterno() {
		return relacionamentoParticipanteExterno;
	}

	public void setRelacionamentoParticipanteExterno(
			Map<RelacionamentoPessoa, ParticipanteProgramaIes> relacionamentoParticipanteExterno) {
		this.relacionamentoParticipanteExterno = relacionamentoParticipanteExterno;
	}

	public Map<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>> getTiposParticipacaoParticipante() {
		return tiposParticipacaoParticipante;
	}

	public void setTiposParticipacaoParticipante(
			Map<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>> tiposParticipacaoParticipante) {
		this.tiposParticipacaoParticipante = tiposParticipacaoParticipante;
	}

	public Map<Pessoa, SicaBolsa> getPessoaSicaBolsa() {
		return pessoaSicaBolsa;
	}

	public void setPessoaSicaBolsa(Map<Pessoa, SicaBolsa> pessoaSicaBolsa) {
		this.pessoaSicaBolsa = pessoaSicaBolsa;
	}

	public Map<RelacionamentoPessoa, VinculoEmprego> getVinculosDocente() {
		return vinculosDocente;
	}

	public void setVinculosDocente(
			Map<RelacionamentoPessoa, VinculoEmprego> vinculosDocente) {
		this.vinculosDocente = vinculosDocente;
	}

	
	public Map<Docente, List<DocenteAfastamento>> getAfastamentosDocente() {
		return afastamentosDocente;
	}

	

	public void setAfastamentosDocente(Map<Docente, List<DocenteAfastamento>> afastamentosDocente) {
		this.afastamentosDocente = afastamentosDocente;
	}

	public Map<Docente, List<DocenteRelacionamentoCategoria>> getCategoriasDocente() {
		return categoriasDocente;
	}

	public void setCategoriasDocente(
			Map<Docente, List<DocenteRelacionamentoCategoria>> categoriasDocente) {
		this.categoriasDocente = categoriasDocente;
	}

	public Map<Long, QuantitativoDocente> getQuantitativoDocente() {
		return quantitativoDocente;
	}

	public void setQuantitativoDocente(
			Map<Long, QuantitativoDocente> quantitativoDocente) {
		this.quantitativoDocente = quantitativoDocente;
	}

	public Map<ProjetoPesquisa, List<MembroProjeto>> getMembrosProjeto() {
		return membrosProjeto;
	}

	public void setMembrosProjeto(
			Map<ProjetoPesquisa, List<MembroProjeto>> membrosProjeto) {
		this.membrosProjeto = membrosProjeto;
	}

	public Map<ProjetoPesquisa, List<FinanciadorProjeto>> getFinanciadoresProjeto() {
		return financiadoresProjeto;
	}

	public void setFinanciadoresProjeto(
			Map<ProjetoPesquisa, List<FinanciadorProjeto>> financiadoresProjeto) {
		this.financiadoresProjeto = financiadoresProjeto;
	}

	public Map<TrabalhoConclusao, HashSet<BancaExaminadora>> getBancaExaminadora() {
		return bancaExaminadora;
	}

	public void setBancaExaminadora(
			Map<TrabalhoConclusao, HashSet<BancaExaminadora>> bancaExaminadora) {
		this.bancaExaminadora = bancaExaminadora;
	}

	public Map<TrabalhoConclusao, HashSet<TrabalhoConclusaoFinanciador>> getFinanciadoresTrabalho() {
		return financiadoresTrabalho;
	}

	public void setFinanciadoresTrabalho(
			Map<TrabalhoConclusao, HashSet<TrabalhoConclusaoFinanciador>> financiadoresTrabalho) {
		this.financiadoresTrabalho = financiadoresTrabalho;
	}

	public Map<Long, List<TrabalhoConclusaoProducao>> getTrabalhoConclusaoProducao() {
		return trabalhoConclusaoProducao;
	}

	public void setTrabalhoConclusaoProducao(
			Map<Long, List<TrabalhoConclusaoProducao>> trabalhoConclusaoProducao) {
		this.trabalhoConclusaoProducao = trabalhoConclusaoProducao;
	}

	public Map<Pessoa, List<Pair<Date, Date>>> getDatasPessoaPrograma() {
		return datasPessoaPrograma;
	}

	public void setDatasPessoaPrograma(
			Map<Pessoa, List<Pair<Date, Date>>> datasPessoaPrograma) {
		this.datasPessoaPrograma = datasPessoaPrograma;
	}

	public Map<Pessoa, Long> getCargaHorariaPessoa() {
		return cargaHorariaPessoa;
	}

	public void setCargaHorariaPessoa(Map<Pessoa, Long> cargaHorariaPessoa) {
		this.cargaHorariaPessoa = cargaHorariaPessoa;
	}

	public Map<RelacionamentoPessoa, VinculoEmprego> getVinculosRelacionamento() {
		return vinculosRelacionamento;
	}

	public void setVinculosRelacionamento(
			Map<RelacionamentoPessoa, VinculoEmprego> vinculosRelacionamento) {
		this.vinculosRelacionamento = vinculosRelacionamento;
	}

	public Map<RelacionamentoPessoa, List<Pair<Date, Date>>> getDatasRelacionamentoPrograma() {
		return datasRelacionamentoPrograma;
	}

	public void setDatasRelacionamentoPrograma(
			Map<RelacionamentoPessoa, List<Pair<Date, Date>>> datasRelacionamentoPrograma) {
		this.datasRelacionamentoPrograma = datasRelacionamentoPrograma;
	}

	public Map<Discente, List<Pair<Date, Date>>> getDatasDiscentePrograma() {
		return datasDiscentePrograma;
	}

	public void setDatasDiscentePrograma(
			Map<Discente, List<Pair<Date, Date>>> datasDiscentePrograma) {
		this.datasDiscentePrograma = datasDiscentePrograma;
	}

	public Map<Docente, List<Pair<Date, Date>>> getDatasDocentePrograma() {
		return datasDocentePrograma;
	}

	public void setDatasDocentePrograma(
			Map<Docente, List<Pair<Date, Date>>> datasDocentePrograma) {
		this.datasDocentePrograma = datasDocentePrograma;
	}

	public Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> getDatasParticipantePrograma() {
		return datasParticipantePrograma;
	}

	public void setDatasParticipantePrograma(
			Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> datasParticipantePrograma) {
		this.datasParticipantePrograma = datasParticipantePrograma;
	}

	public Map<PosDoc, List<Pair<Date, Date>>> getDatasPosDocPrograma() {
		return datasPosDocPrograma;
	}

	public void setDatasPosDocPrograma(Map<PosDoc, List<Pair<Date, Date>>> datasPosDocPrograma) {
		this.datasPosDocPrograma = datasPosDocPrograma;
	}

	public Map<Discente, List<Orientacao>> getOrientacoes() {
		return orientacoes;
	}

	public void setOrientacoes(Map<Discente, List<Orientacao>> orientacoes) {
		this.orientacoes = orientacoes;
	}

	public Map<Discente, TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(
			Map<Discente, TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public Map<ProjetoPesquisa, HistoricoProjetoPesquisa> getSituacaoInicialProjeto() {
		return situacaoInicialProjeto;
	}

	public void setSituacaoInicialProjeto(
			Map<ProjetoPesquisa, HistoricoProjetoPesquisa> situacaoInicialProjeto) {
		this.situacaoInicialProjeto = situacaoInicialProjeto;
	}

	public List<ProgramaInstituicaoEnsino> getListaProgramaIes() {
		return listaProgramaIes;
	}

	public void setListaProgramaIes(List<ProgramaInstituicaoEnsino> listaProgramaIes) {
		this.listaProgramaIes = listaProgramaIes;
	}

	public Map<ParticipanteProgramaIes, Boolean> getAtividadeParticipante() {
		return atividadeParticipante;
	}

	public void setAtividadeParticipante(Map<ParticipanteProgramaIes, Boolean> atividadeParticipante) {
		this.atividadeParticipante = atividadeParticipante;
	}

	public List<InstituicaoEnsino> getInstituicoesParticipantes() {
		return instituicoesParticipantes;
	}

	public void setInstituicoesParticipantes(
			List<InstituicaoEnsino> instituicoesParticipantes) {
		this.instituicoesParticipantes = instituicoesParticipantes;
	}

	public Map<Pessoa, List<Discente>> getPessoasDiscente() {
		return pessoasDiscente;
	}

	public void setPessoasDiscente(Map<Pessoa, List<Discente>> pessoasDiscente) {
		this.pessoasDiscente = pessoasDiscente;
	}

	public Map<RelacionamentoPessoa, PosDoc> getRelacionamentoPosDoc() {
		return relacionamentoPosDoc;
	}

	public void setRelacionamentoPosDoc(Map<RelacionamentoPessoa, PosDoc> relacionamentoPosDoc) {
		this.relacionamentoPosDoc = relacionamentoPosDoc;
	}

    public Map<Docente, List<AssociacaoDocenteMinterDinter>> getAssociacoesDocenteMinterDinter() {
        return associacoesDocenteMinterDinter;
    }

    public void setAssociacoesDocenteMinterDinter(Map<Docente, List<AssociacaoDocenteMinterDinter>> associacoesDocenteMinterDinter) {
        this.associacoesDocenteMinterDinter = associacoesDocenteMinterDinter;
    }

    public Map<RelacionamentoPessoa, Egresso> getRelacionamentoEgresso() {      return relacionamentoEgresso;   }

    public void setRelacionamentoEgresso(Map<RelacionamentoPessoa, Egresso> relacionamentoEgresso) {      this.relacionamentoEgresso = relacionamentoEgresso;   }

	public Map<Docente, List<MotivoAfastamento>> getMotivosAfastamentos() {
		return motivosAfastamentos;
	}

	public void setMotivosAfastamentos(Map<Docente, List<MotivoAfastamento>> motivosAfastamentos) {
		this.motivosAfastamentos = motivosAfastamentos;
	}

	public Map<Discente, List<DiscenteAfastamento>> getAfastamentosDiscente() {
		return afastamentosDiscente;
	}

	public void setAfastamentosDiscente(Map<Discente, List<DiscenteAfastamento>> afastamentosDiscente) {
		this.afastamentosDiscente = afastamentosDiscente;
	}

    

    
}