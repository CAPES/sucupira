package br.gov.capes.sucupirabase.seguranca.acesso;

import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Entidade que mapeia as informações de acesso do usuário na plataforma Sucupira
 * 
 * @author Gleydson
 *
 */
public class DadosAcesso {
	
	private UsuarioSucupira usuario;
	
	private boolean gestaoProgramas;
	
	private boolean moduloIndicadores;
	
	private boolean moduloIntegracaoIes;
	
	private boolean gestaoInformacao;
	
	private boolean gestaoPlanejamento;
	
	private boolean coordenadorPrograma;
	
	private boolean coordenadorAgenciaFomento;
	
	private boolean coordenadorArea;
	
	private boolean coordenadorAreaAdjunto;
	
	private boolean coordenadorAreaAdjuntoProfissional;
	
	private boolean proReitor;
	
	private boolean gestaoCursosNovos;
	
	private boolean gestaoAvaliacaoProgramas;
	
	private boolean gestaoQualis;
	
	private boolean gestaoMinterDinter;
	
	private boolean gestorDAV;
	
	private boolean programaRede;
	
	private boolean administracao;
	
	private boolean gerenteDTI;
	
	private boolean cau;
	
	private boolean consultor;
	
	private boolean consultorAvaliacao;
	
	private boolean consultorMinterDinter;
	
	private boolean consultorQualis;
	
	private boolean gestorCAPES;
	
	private boolean ctc;
	
	private boolean moduloEleicao;
	
	private boolean associacaoSociedadeCientifica;
	
	private boolean eleitor;
	
	private boolean gestaoRecursos;
	
	private boolean gestaoProducaoIntelectual;
	
	private boolean secretarioPpg;
	
	public DadosAcesso(UsuarioSucupira usuario){
		this.usuario = usuario;
	}
	
	/**
	 * Responsável pelas informação do usuário que vai logar
	 * 
	 * @param usuario
	 * @param padrao
	 */
	public DadosAcesso(UsuarioSucupira usuario, boolean padrao){
		this.usuario = usuario;
		this.gestaoProgramas = padrao;
		this.gestaoInformacao= padrao;
		this.gestaoPlanejamento= padrao;
		this.coordenadorPrograma= padrao;
		this.coordenadorAgenciaFomento = padrao;
		this.coordenadorArea= padrao;
		this.coordenadorAreaAdjunto= padrao;
		this.coordenadorAreaAdjuntoProfissional= padrao;
		this.proReitor= padrao;
		this.gestaoCursosNovos = padrao;
		this.gestaoMinterDinter = padrao;
		this.gestaoQualis = padrao;
		this.gestorDAV = padrao;
		this.administracao = padrao;
		this.gerenteDTI = padrao;
		this.consultor = padrao;
		this.consultorAvaliacao = padrao;
		this.consultorMinterDinter = padrao;
		this.consultorQualis = padrao;
		this.gestorCAPES = padrao;
		this.ctc = padrao;
		this.moduloIndicadores = padrao;
		this.moduloIntegracaoIes = padrao;
		this.moduloEleicao = padrao;
		this.associacaoSociedadeCientifica = padrao;
		this.eleitor = padrao;
		this.gestaoRecursos = padrao;
		this.gestaoProducaoIntelectual = padrao;
		this.secretarioPpg = padrao;
	}
	
	public boolean isGestorCapes() {
		return gestorCAPES;
	}

	public void setGestorCapes(boolean gestorCAPES) {
		this.gestorCAPES = gestorCAPES;
	}
	
	public boolean isGestaoProgramas() {
		return gestaoProgramas;
	}

	public void setGestaoProgramas(boolean gestaoProgramas) {
		this.gestaoProgramas = gestaoProgramas;
	}

	public boolean isGestaoInformacao() {
		return gestaoInformacao;
	}

	public void setGestaoInformacao(boolean gestaoInformacao) {
		this.gestaoInformacao = gestaoInformacao;
	}

	public boolean isCoordenadorPrograma() {
		return coordenadorPrograma;
	}

	public void setCoordenadorPrograma(boolean coordenadorPrograma) {
		this.coordenadorPrograma = coordenadorPrograma;
	}

	public boolean isProReitor() {
		return proReitor;
	}

	public void setProReitor(boolean proReitor) {
		this.proReitor = proReitor;
	}

	public UsuarioSucupira getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioSucupira usuario) {
		this.usuario = usuario;
	}

	public boolean isGestaoPlanejamento() {
		return gestaoPlanejamento;
	}

	public void setGestaoPlanejamento(boolean gestaoPlanejamento) {
		this.gestaoPlanejamento = gestaoPlanejamento;
	}

	public boolean isCoordenadorArea() {
		return coordenadorArea;
	}

	public void setCoordenadorArea(boolean coordenadorArea) {
		this.coordenadorArea = coordenadorArea;
	}
	
	public boolean isCoordenadorAreaAdjunto() {
		return coordenadorAreaAdjunto;
	}

	public void setCoordenadorAreaAdjunto(boolean coordenadorAreaAdjunto) {
		this.coordenadorAreaAdjunto = coordenadorAreaAdjunto;
	}
	
	public boolean isCoordenadorAreaAdjuntoProfissional() {
		return coordenadorAreaAdjuntoProfissional;
	}

	public void setCoordenadorAreaAdjuntoProfissional(boolean coordenadorAreaAdjuntoProfissional) {
		this.coordenadorAreaAdjuntoProfissional = coordenadorAreaAdjuntoProfissional;
	}

	public boolean isGestaoCursosNovos() {
		return gestaoCursosNovos;
	}

	public void setGestaoCursosNovos(boolean gestaoCursosNovos) {
		this.gestaoCursosNovos = gestaoCursosNovos;
	}

	public boolean isGestaoQualis() {
		return gestaoQualis;
	}

	public void setGestaoQualis(boolean gestaoQualis) {
		this.gestaoQualis = gestaoQualis;
	}

	public boolean isGestaoMinterDinter() {
		return gestaoMinterDinter;
	}

	public void setGestaoMinterDinter(boolean gestaoMinterDinter) {
		this.gestaoMinterDinter = gestaoMinterDinter;
	}

	public boolean isGestorDAV() {
		return gestorDAV;
	}

	public void setGestorDAV(boolean gestorDAV) {
		this.gestorDAV = gestorDAV;
	}

	public boolean isProgramaRede() {
		return programaRede;
	}

	public void setProgramaRede(boolean programaRede) {
		this.programaRede = programaRede;
	}

	public boolean isAdministracao() {
		return administracao;
	}

	public void setAdministracao(boolean administracao) {
		this.administracao = administracao;
	}

	public boolean isGestaoAvaliacaoProgramas() {
		return gestaoAvaliacaoProgramas;
	}

	public void setGestaoAvaliacaoProgramas(boolean gestaoAvaliacaoProgramas) {
		this.gestaoAvaliacaoProgramas = gestaoAvaliacaoProgramas;
	}

	public boolean isGerenteDTI() {
		return gerenteDTI;
	}

	public void setGerenteDTI(boolean gerenteDTI) {
		this.gerenteDTI = gerenteDTI;
	}

	public boolean isCau() {
		return cau;
	}

	public void setCau(boolean cau) {
		this.cau = cau;
	}

	public boolean isConsultor() {
		return consultor;
	}

	public void setConsultor(boolean consultor) {
		this.consultor = consultor;
	}

	public boolean isCtc() {
		return ctc;
	}

	public void setCtc(boolean ctc) {
		this.ctc = ctc;
	}

	public boolean isConsultorAvaliacao() {
		return consultorAvaliacao;
	}

	public void setConsultorAvaliacao(boolean consultorAvaliacao) {
		this.consultorAvaliacao = consultorAvaliacao;
	}

	public boolean isConsultorMinterDinter() {
		return consultorMinterDinter;
	}

	public void setConsultorMinterDinter(boolean consultorMinterDinter) {
		this.consultorMinterDinter = consultorMinterDinter;
	}

	public boolean isConsultorQualis() {
		return consultorQualis;
	}

	public void setConsultorQualis(boolean consultorQualis) {
		this.consultorQualis = consultorQualis;
	}

	public boolean isCoordenadorAgenciaFomento() {
		return coordenadorAgenciaFomento;
	}

	public void setCoordenadorAgenciaFomento(boolean coordenadorAgenciaFomento) {
		this.coordenadorAgenciaFomento = coordenadorAgenciaFomento;
	}

	public boolean isModuloIndicadores() {
		return moduloIndicadores;
	}

	public void setModuloIndicadores(boolean moduloIndicadores) {
		this.moduloIndicadores = moduloIndicadores;
	}

	public boolean isModuloIntegracaoIes() {
		return moduloIntegracaoIes;
	}

	public void setModuloIntegracaoIes(boolean moduloIntegracaoIes) {
		this.moduloIntegracaoIes = moduloIntegracaoIes;
	}

	public boolean isModuloEleicao() {
		return moduloEleicao;
	}

	public void setModuloEleicao(boolean moduloEleicao) {
		this.moduloEleicao = moduloEleicao;
	}

	public boolean isAssociacaoSociedadeCientifica() {
		return associacaoSociedadeCientifica;
	}

	public void setAssociacaoSociedadeCientifica(boolean associacaoSociedadeCientifica) {
		this.associacaoSociedadeCientifica = associacaoSociedadeCientifica;
	}

	public boolean isGestorCAPES() {
		return gestorCAPES;
	}

	public void setGestorCAPES(boolean gestorCAPES) {
		this.gestorCAPES = gestorCAPES;
	}

	public boolean isEleitor() {
		return eleitor;
	}

	public void setEleitor(boolean eleitor) {
		this.eleitor = eleitor;
	}
	
	public boolean isGestaoRecursos() {
		return gestaoRecursos;
	}

	public void setGestaoRecursos(boolean gestaoRecursos) {
		this.gestaoRecursos = gestaoRecursos;
	}
	
	public boolean isGestaoProducaoIntelectual() {
		return gestaoProducaoIntelectual;
	}
	
	public void setGestaoProducaoIntelectual(boolean gestaoProducaoIntelectual) {
		this.gestaoProducaoIntelectual = gestaoProducaoIntelectual;
	}

	public boolean isSecretarioPpg() {
		return secretarioPpg;
	}

	public void setSecretarioPpg(boolean secretarioPpg) {
		this.secretarioPpg = secretarioPpg;
	}

	public boolean isModuloCoordenador() {
		return isCoordenadorPrograma() || isSecretarioPpg();
	}
	
}