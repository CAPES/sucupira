package br.gov.capes.sucupirabase.seguranca.acesso;

import java.util.HashMap;
import java.util.Map;

/**
 * Responsável pelo controle de acesso aos módulos Sucupira
 * 
 * @author Mário Melo
 *
 */
public final class Modulo {
	
	public static final long PORTAL_MODULOS = 1;
	
	public static final long GESTAO_PPG = 2;
	
	public static final long COLETA_ONLINE = 3;
	
	public static final long PORTAL_COORDENADOR_PPG = 4;
	
	public static final long PORTAL_PRO_REITOR = 5;
	
	public static final long PORTAL_COLETA = 6;
	
	public static final long GESTAO_PLANEJAMENTO = 7;
	
	public static final long PORTAL_COORDENADOR_AREA = 8;
	
	public static final long GESTAO_CURSOS_NOVOS = 9;
	
	public static final long GESTAO_QUALIS = 10;
	
	public static final long GESTAO_MINTER_DINTER = 11;

	public static final long PORTAL_GESTOR_CAPES = 12;
	
	public static final long ADMINISTRACAO = 13;
	
	public static final long AVALIACAO_PROGRAMAS = 14;
	
	public static final long PORTAL_CONSULTOR = 15;
	
	public static final long PORTAL_CTC = 16;
	
	public static final long PORTAL_COORDENADOR_AGENCIA_FOMENTO = 17;
	
	public static final long MODULO_INDICADORES = 18;
	
	public static final long GESTAO_GERENTE_DTI = 19;
	
	public static final long MODULO_INTEGRACAO_IES = 20;
	
	public static final long ELEICAO = 21;
	
	public static final long PORTAL_SOCIEDADES = 22;
	
	public static final long GESTAO_RECURSOS = 23;
	
	public static final long GESTAO_PRODUCAO_INTELECTUAL = 24;
	
	public static Map<Long,Modulo> mapa;
	
	static{
		mapa = new HashMap<Long,Modulo>();
		mapa.put(PORTAL_MODULOS,new Modulo(PORTAL_MODULOS,"Painel de Módulos","/portais/menu_portal"));
		mapa.put(GESTAO_PPG,new Modulo(GESTAO_PPG,"Gestão de Programas","/gestaoppg/index"));
		mapa.put(COLETA_ONLINE,new Modulo(COLETA_ONLINE,"Gestão da Informação","/coleta_online/index"));
		mapa.put(PORTAL_COORDENADOR_PPG,new Modulo(PORTAL_COORDENADOR_PPG,"Portal do Coordenador","/portais/coord_programa/index"));
		mapa.put(PORTAL_COLETA,new Modulo(PORTAL_COLETA,"Coleta Online","/coleta_online/portal/index"));
		mapa.put(GESTAO_PLANEJAMENTO,new Modulo(GESTAO_PLANEJAMENTO,"Gestão e Planejamento da Avaliação","/gestao_planejamento/index"));
		mapa.put(PORTAL_PRO_REITOR,new Modulo(PORTAL_PRO_REITOR,"Portal da Instituição de Ensino","/portais/ies/index"));
		mapa.put(PORTAL_COORDENADOR_AREA,new Modulo(PORTAL_COORDENADOR_AREA,"Portal do Coordenador de área","/portais/coord_area/index"));
		mapa.put(GESTAO_CURSOS_NOVOS,new Modulo(GESTAO_CURSOS_NOVOS,"Gestão da Avaliação de Cursos Novos","/cursos_novos/index"));
		mapa.put(GESTAO_QUALIS,new Modulo(GESTAO_QUALIS,"Gestão Qualis","/gestao_qualis/index"));
		mapa.put(GESTAO_MINTER_DINTER,new Modulo(GESTAO_MINTER_DINTER,"Gestão de Projetos de Cooperação entre Instituições","/gestao_minter_dinter/index"));
		mapa.put(PORTAL_GESTOR_CAPES,new Modulo(PORTAL_GESTOR_CAPES,"Portal Gestor da CAPES","/portais/gestor_capes/index"));
		mapa.put(ADMINISTRACAO, new Modulo(ADMINISTRACAO, "Administração", "/adm/index"));
		mapa.put(AVALIACAO_PROGRAMAS, new Modulo(AVALIACAO_PROGRAMAS, "Gestão de Avaliação de Programas", "/avaliacao_programas/index"));
		mapa.put(PORTAL_CONSULTOR, new Modulo(PORTAL_CONSULTOR, "Portal do Consultor", "/portais/consultor/index"));
		mapa.put(PORTAL_CTC, new Modulo(PORTAL_CTC, "Portal do CTC", "/portais/ctc/index"));
		mapa.put(PORTAL_COORDENADOR_AGENCIA_FOMENTO, new Modulo(PORTAL_COORDENADOR_AGENCIA_FOMENTO, "Portal do Coordenador de Agência Fomento", "/portais/coord_agencia_fomento/index"));
		mapa.put(MODULO_INDICADORES, new Modulo(MODULO_INDICADORES, "Portal de Indicadores", "/indicadores/index"));
		mapa.put(GESTAO_GERENTE_DTI, new Modulo(GESTAO_GERENTE_DTI, "Gestão Gerente DTI", "/gestao_gerente_dti/index"));
		mapa.put(MODULO_INTEGRACAO_IES, new Modulo(MODULO_INTEGRACAO_IES, "Portal de Integração Ies", "/integracao_ies/index"));
		mapa.put(ELEICAO, new Modulo(ELEICAO, "Gestão Indicação de Coordenadores de Área", "/eleicao/index"));
		mapa.put(PORTAL_SOCIEDADES, new Modulo(PORTAL_SOCIEDADES, "Portal de Sociedades Científicas", "/portais/sociedades/index"));
		mapa.put(GESTAO_RECURSOS, new Modulo(GESTAO_RECURSOS, "Gestão de Recursos", "/gestao_recursos/index"));
		mapa.put(GESTAO_PRODUCAO_INTELECTUAL, new Modulo(GESTAO_PRODUCAO_INTELECTUAL, "Gestão de Produção Intelectual", ""));
	}
	
	private long id;
	
	private String nome;
	
	private String pagina;
	
	public Modulo(long id){
		this.id = id;
	}
	
	private Modulo(long id, String nome, String pagina){
		this.id = id;
		this.nome = nome;
		this.pagina = pagina;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getPagina() {
		return pagina;
	}

	public void setPagina(String pagina) {
		this.pagina = pagina;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Modulo other = (Modulo) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
	public static Modulo getModulo(long id){
		return mapa.get(id);
	}
	
	public static String getPaginaModulo(long id){
		return mapa.get(id).getPagina();
	}
	
	public boolean isGestaoPpg(){
		return id == GESTAO_PPG;
	}
	
	public boolean isColetaOnline(){
		return id == COLETA_ONLINE;
	}
	
	public boolean isPortalCoordenadorPpg(){
		return id == PORTAL_COORDENADOR_PPG;
	}
	
	public boolean isPortalColeta(){
		return id == PORTAL_COLETA;
	}
	
	public boolean isGestaoPlanejamento(){
		return id == GESTAO_PLANEJAMENTO;
	}
	
	public boolean isPortalProReitor(){
		return id == PORTAL_PRO_REITOR;
	}
	
	public boolean isPortalCoordenadorArea(){
		return id == PORTAL_COORDENADOR_AREA;
	}
	
	public boolean isGestaoCursos(){
		return id == GESTAO_CURSOS_NOVOS;
	}
	
	public boolean isGestaoQualis(){
		return id == GESTAO_QUALIS;
	}
	
	public boolean isGestaoMinterDinter(){
		return id == GESTAO_MINTER_DINTER;
	}
	
	public boolean isPortalGestorCapes(){
		return id == PORTAL_GESTOR_CAPES;
	}
	
	public boolean isAdministracao(){
		return id == ADMINISTRACAO;
	}
	
	public boolean isAvaliacaoProgramas(){
		return id == AVALIACAO_PROGRAMAS;
	}
	
	public boolean isPortalConsultor(){
		return id == PORTAL_CONSULTOR;
	}
	
	public boolean isPortalCtc(){
		return id == PORTAL_CTC;
	}
	
	public boolean isPortalCoordenadorAgenciaFomento(){
		return id == PORTAL_COORDENADOR_AGENCIA_FOMENTO;
	}
	
	public boolean isPortalModulos(){
		return id == PORTAL_MODULOS;
	}
	
	public boolean isModuloIndicadores(){
		return id == MODULO_INDICADORES;
	}
	
	public boolean isGestaoGerenteDti(){
		return id == GESTAO_GERENTE_DTI;
	}
	
	public boolean isModuloIntegracaoIes(){
		return id == MODULO_INTEGRACAO_IES;
	}
	
	public boolean isModuloEleicao(){
		return id == ELEICAO;
	}
	
	public boolean isPortalSociedades(){
		return id == PORTAL_SOCIEDADES;
	}
}