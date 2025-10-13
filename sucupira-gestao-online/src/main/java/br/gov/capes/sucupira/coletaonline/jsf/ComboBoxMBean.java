package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dao.MunicipioDao;
import br.gov.capes.corporativo.dao.RegiaoDao;
import br.gov.capes.corporativo.dao.UFDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.StatusJuridicoIes;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.NaturezaProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.SituacaoProjetoDao;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.AssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.TipoAssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dao.TipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por centralizar os comboBox mais utilizados, desde que não necessitem de métodos de sessão
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@RequestScoped
public class ComboBoxMBean extends ProgramaIesMBean{

	/**
	 * Restorna a lista de itens das situações do projeto
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoesProjeto() throws Exception{
		return toSelectItens(getDao(SituacaoProjetoDao.class).findAllAtivosProjetado(), "id", "nome");
	}

	/**
	 * Retorna o combo de situações do programa
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacaoPrograma() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		
		Collection<TipoSituacao> situacoes = getGenericDao().getAll(TipoSituacao.class);
		for(TipoSituacao s : situacoes ) {
			if(s.getId() != TipoSituacao.CADASTRO_EM_ANDAMENTO)
				itens.add(new SelectItem(s.getId(), s.getDenominacao()));
		}
		
		return itens;
	}
	
	/**
	 * Retorna as categorias de pessoas possíveis
	 * @return
	 */
	public Collection<SelectItem> getCategoriasPessoa(){
		Collection<SelectItem> categorias = new ArrayList<SelectItem>();
		
		categorias.add(new SelectItem(TipoPapelPessoa.TIPO_PAPEL_DISCENTE, "Discente"));
		categorias.add(new SelectItem(TipoPapelPessoa.TIPO_PAPEL_DOCENTE, "Docente"));
		categorias.add(new SelectItem(TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO, "Participante Externo"));
		categorias.add(new SelectItem(TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR, "Pós-Doc"));
        categorias.add(new SelectItem(TipoPapelPessoa.TIPO_PAPEL_EGRESSO, "Egresso"));
		
		return categorias;
	}
	
	/**
	 * Método responsável por recuperar a situações de um discente
	 * 
	 * @return
	 */
	public List<SelectItem> getSituacoesDiscente(){
		return toSelectItens(getDao(DiscenteSituacaoDao.class).getAllSituacoesDiscenteAtivas(), "id", "denominacao");
	}
	
	/**
	 * Método responsável por recuperar os níveis de ensino de um discente por programa
	 * 
	 * @return
	 */
	public List<SelectItem> getGrausDiscente(long idPrograma){
		List<GrauAcademico> niveis = getDao(GrauAcademicoDao.class).findByProgramaSituacaoCursoExclusao(idPrograma, TipoSituacao.DESATIVADO);
		niveis.add(new GrauAcademico(GrauAcademico.BACHARELADO));
		return toSelectItens(niveis, "id", "denominacao");
	}
	
	/**
	 * Retorna um comboBox com todos os eventos possíveis
	 * @return
	 */
	public List<SelectItem> getEventosFormulario(){
		return toSelectItens(getDao(EventoDao.class).findAllAtivos(true, Evento.getEventosFormulario()), "id", "denominacao");
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 */
	public List<SelectItem> getAnosColeta(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		
		int anoAtual = CalendarUtil.getAnoAtual();
		for(int i = anoAtual; i > MENOR_ANO_BASE_COLETA; i--)
			lista.add(new SelectItem(i, i+""));
		
		return lista;
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 */
	public List<SelectItem> getAnosPaginaPublica() throws DAOException {
        List<SelectItem> lista = new ArrayList<SelectItem>();
        Integer anoAtual = CalendarUtil.getAnoAtual();

        Integer anoBase = ParametroHelper.getInstance().getParametroInt(ParametrosGerais.INICIO_ANO_CONSULTA_PUBLICA);

        for(int i = anoBase ; i <= anoAtual ; i++) {
            lista.add(new SelectItem(i));
        }


        return lista;

	}
	
	/**
	 * Retorna todas as categorias de {@link SicaBolsa} em um combo
	 * @return
	 */
	public List<SelectItem> getCategoriaSicaBolsa(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		
		List<String> categorias = getDao(SicaBolsaDao.class).findAllCategorias();
		for(String s : categorias)
			lista.add(new SelectItem(s, s));
		
		return lista;
	}
	
	/**
	 * Responsável por recuperar os calendários em aberto de um determinado programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws Exception
	 */
	public Collection<SelectItem> getCalendariosAbertosByPrograma(long idPrograma) throws DAOException {	
		List<CalendarioColetaDados> calendarios = new ArrayList<CalendarioColetaDados>();
		
		calendarios.addAll(getDao(CalendarioColetaDadosDao.class).findVigente(Arrays.asList(idPrograma)));	
		
		return toSelectItens(calendarios, "id", "denominacao");
	}
	
	public Collection<SelectItem> getCalendarios() throws DAOException {	
		List<CalendarioColetaDados> calendarios = getDao(CalendarioColetaDadosDao.class).findAll(CalendarioColetaDados.class, "anoBase", "desc");
		List<CalendarioColetaDados> calendariosFiltrados = new ArrayList<>();
		for (CalendarioColetaDados calendario : calendarios) {
			if (calendario.getAnoBase() != null && calendario.getAnoBase() > 0 && calendario.getEvento().getId() == 1) {
				calendariosFiltrados.add(calendario);
			}
		}
		return toSelectItens(calendariosFiltrados, "id", "denominacao");
	}
	
	/**
	 * Retorna todos os calendários não excluidos
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getCalendariosColeta() throws DAOException {		
		return toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeral(), "id", "denominacao");
	}
	
	/**
	 * Retorna todos os calendários não excluidos a partir de 2013
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getCalendariosColetaAPartir2013() throws DAOException {	
		return toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeralAPartir2013(), "id", "denominacao");
	}
	
	/**
	 * Combo de de área de avaliação
	 * @return
	 */
	public List<SelectItem> getAreasAvaliacao(){
		List<AreaAvaliacao> areas = getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao();
		return toSelectItens(areas, "id", "nome");
	}
	
	/**
	 * Combo de todos os conceitos de curso
	 * @return
	 */
	public List<SelectItem> getConceitosCurso(){
		return CursoConceito.getAllComboCursoConceito();
	}
	
	/**
	 * Combo dos conceitos de Avaliação de curso
	 * @return
	 */
	public List<SelectItem> getConceitosCursoAvaliacao(){
		return CursoConceito.getComboCursoConceitoAvaliacao();
	}
	
	/**
	 * Combo de modalidades de programa
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesPrograma() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(ProgramaModalidade.ACADEMICO, "ACADÊMICO"));
		itens.add(new SelectItem(ProgramaModalidade.PROFISSIONAL, "PROFISSIONAL"));
		return itens;
	}
	
	public Collection<SelectItem> getModalidadesEnsino() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(ModalidadeEnsino.MODALIDADE_PRESENCIAL, "Educação Presencial"));
		itens.add(new SelectItem(ModalidadeEnsino.MODALIDADE_EAD, "Educação a Distância"));
		return itens;
	}
	
	/**
	 * Combo de regimes letivos ativos
	 * @return
	 */
	public Collection<SelectItem> getRegimesLetivos() {	
		List<TipoRegimeLetivo> tiposRegimeLetivo = getDao(TipoRegimeLetivoDao.class).findAllAtivos();
		return toSelectItens(tiposRegimeLetivo, "id", "denominacao");	
	}
	
	/**
	 * Retorna todas as regiões do brasil
	 * @return
	 */
	public Collection<SelectItem> getRegioes() {
		return toSelectItens(getDao(RegiaoDao.class).findAllProjetado(), "id", "nmRegiao");
	}
	
	/**
	 * Combo de UFs
	 * @return
	 */
	public Collection<SelectItem> getUfs() {
		return toSelectItens(getDao(UFDao.class).findAllProjetada(0), "id", "nmUf");
	}
	
	/**
	 * Retorna as Ufs de uma Regiao
	 * @param idRegiao
	 * @return
	 */
	public Collection<SelectItem> getUfs(long idRegiao) {
		return toSelectItens(getDao(UFDao.class).findAllProjetada(idRegiao), "id", "nmUf");
	}
	
	/**
	 * Combo de Municipio filtrado pela UF
	 * @return
	 */
	public Collection<SelectItem> getMunicipios() {
		return toSelectItens(getDao(MunicipioDao.class).findBrasileirosByUF(0), "id", "nmMunicipio");
	}
	
	/**
	 * Combo de Municipio filtrado pela UF pelo municipio
	 * @return
	 */
	public Collection<SelectItem> getMunicipios(long idUf) {
		return toSelectItens(getDao(MunicipioDao.class).findBrasileirosByUF(idUf), "id", "nmMunicipio");
	}
	
	/**
	 * Retorna as instituições de ensino de um programa
	 * @param idPrograma
	 * @return
	 */
	public Collection<SelectItem> getInstituicoesEnsino(long idPrograma) {
		if(idPrograma > 0){
			return toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(idPrograma, null, null), "id", "nomeSigla");
		}else{
			return new ArrayList<SelectItem>(); 
		}
	}

	/**
	 * Retorna um comboBox de status jurídicos de IES
	 * @return
	 */
	public Collection<SelectItem> getStatusJuridicoIes() {
		return toSelectItens(StatusJuridicoIes.getSituacoes(), "status", "descricao");
	}
	
	/**
	 * Responsável por recuperar todas as naturezas de projeto de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getNaturezasProjeto() throws Exception{
		return toSelectItens(getDao(NaturezaProjetoDao.class).findAllAtivosProjetado(), "id", "nome");
	}
	
	/**
	 * Retorna todas as {@link ClientelaDetalhePeriodo}
	 * @return
	 */
	public Collection<SelectItem> getClientelaDetalhePeriodo() {
		return getClientelaDetalhePeriodo(0);
	}
	
	/**
	 * Retorna todas as {@link ClientelaDetalhePeriodo} de um calendário
	 * @param idCalendario
	 * @return
	 */
	public Collection<SelectItem> getClientelaDetalhePeriodo(long idCalendario) {
		return getClientelaDetalhePeriodo(idCalendario, 0);
	}
	
	/**
	 * Retorna todas as {@link ClientelaDetalhePeriodo} de um calendário e programa
	 * @param idCalendario
	 * @param idPrograma
	 * @return
	 */
	public Collection<SelectItem> getClientelaDetalhePeriodo(long idCalendario, long idPrograma) {
		return toSelectItens(getDao(ClientelaDetalhePeriodoDao.class).findGeralAtivo(idCalendario, idPrograma), "id", "denominacao");
	}
	
	/**
	 * Retorna todos os {@link AssuntoNormativo} ativos
	 * @return
	 */
	public Collection<SelectItem> getAssuntosNormativosAtivos(){
		return toSelectItens(getDao(AssuntoNormativoDao.class).findGeral(null, true), "id", "nome");
	}
	
	/**
	 * Retorna todos os {@link TipoAssuntoNormativo} ativos
	 * @return
	 */
	public Collection<SelectItem> getTiposAssuntoNormativoAtivos(){
		return toSelectItens(getDao(TipoAssuntoNormativoDao.class).findGeral(null, true), "id", "nome");
	}
	
	public Collection<SelectItem> getAnosTitulacao(){
		List<String> anos = CalendarUtil.getColecaoAnos(1900, CalendarUtil.getAnoAtual());
		
		if (!anos.isEmpty()) {
			Collections.sort(anos, Collections.reverseOrder());
		}
		return toSelectItens(anos);
	}
	
	public List<SelectItem> getSexo(){
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem('M', "Masculino"));
		itens.add(new SelectItem('F', "Feminino"));
		itens.add(new SelectItem('X', "Não Informado"));
		
		return itens;
	}
	
	public List<SelectItem> getSimNao() {
		List<SelectItem> simNao = new ArrayList<SelectItem>();
		
		simNao.add(new SelectItem(Boolean.TRUE, "Sim"));
		simNao.add(new SelectItem(Boolean.FALSE, "Não"));
		
		return simNao;
	}
	
	public List<SelectItem> getConceitosAprovacao() {
		List<SelectItem> simNao = new ArrayList<SelectItem>();
		
		simNao.add(new SelectItem(Boolean.TRUE, "Aprovado"));
		simNao.add(new SelectItem(Boolean.FALSE, "Não Aprovado"));
		
		return simNao;
	}
}
