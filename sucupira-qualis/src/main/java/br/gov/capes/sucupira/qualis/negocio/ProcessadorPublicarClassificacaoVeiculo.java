package br.gov.capes.sucupira.qualis.negocio;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.HeuristicMixedException;
import javax.transaction.HeuristicRollbackException;
import javax.transaction.NotSupportedException;
import javax.transaction.RollbackException;
import javax.transaction.SystemException;
import javax.transaction.UserTransaction;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.qualis.dao.ArquivoPublicoQualisDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ArquivoPublicoQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorPublicarClassificacaoVeiculo extends ProcessadorSucupira{
	
	@Resource
	private UserTransaction userTransaction;
	
	@Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados*/
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private ProcessadorClassificacaoVeiculo processador;
	
	/**
	 * Responsável por publicar as classificações de uma determinada área e evento de classificação.
	 * 
	 * @param area
	 * @param evento
	 * @return 
	 * @throws Exception 
	 */
	@Asynchronous
	public void publicar(Collection<AreaAvaliacao> areas, EventoClassificacao evento, UsuarioSucupira usuarioLogado) throws Exception{		
		try {
			activateSessionContext(usuarioLogado);
			
			beginTransaction();
			
			for(AreaAvaliacao area : areas) {
				if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
					FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());				
					if(ValidatorUtil.isNotEmpty(faseEventoArea)){
						if(ValidatorUtil.isNotEmpty(faseEventoArea.getSituacao()) 
							&& ValidatorUtil.isNotEmpty(faseEventoArea.getSituacao().getTipo())
							&& faseEventoArea.getSituacao().getTipo().getId() == TipoSituacaoFaseEventoArea.PUBLICADO)
							continue;
						
						SituacaoFaseEventoArea situacao = new SituacaoFaseEventoArea();
						situacao.setFase(faseEventoArea);
						situacao.setTipo(new TipoSituacaoFaseEventoArea(TipoSituacaoFaseEventoArea.PUBLICADO));
						
						save(situacao);
						
						getGenericDao().updateField(FaseEventoArea.class, faseEventoArea.getId(), "situacao.id", situacao.getId());
						
						faseEventoArea.setSituacao(situacao);
					}
				}
			}
			
			Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaClassificacoes = getDao(ClassificacaoVeiculoDao.class).findClassificacoesGroupByFaseEventoArea(evento.getId(), areas);
			Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaClassificacoesExcel = getDao(ClassificacaoVeiculoDao.class).findClassificacoesGroupByFaseEventoAreaExcel(evento.getId(), areas);
			Map<AreaAvaliacao, ArquivoPublicoQualis> mapaArquivosExistentes = getDao(ArquivoPublicoQualisDao.class).findArquivosGroupByArea(evento.getId(), areas);
			
			for(Entry<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> entry : mapaClassificacoesExcel.entrySet()){
				Arquivo documento = new Arquivo(montarArquivo(entry.getKey(), entry.getValue()));
				
				long idDocumento = service.inserirArquivo(documento, usuarioLogado.getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_PUBLICO_QUALIS);
				
				ArquivoPublicoQualis arquivo = null;
				
				if(mapaArquivosExistentes.containsKey(entry.getKey().getArea())){
					arquivo = mapaArquivosExistentes.get(entry.getKey().getArea());
					arquivo.setIdDocumento(idDocumento);
					getGenericDao().updateField(ArquivoPublicoQualis.class, arquivo.getId(), "idDocumento", idDocumento);
				}else{
					arquivo = new ArquivoPublicoQualis();
					arquivo.setEvento(entry.getKey().getEvento());
					arquivo.setArea(entry.getKey().getArea());
					arquivo.setIdDocumento(idDocumento);
					arquivo.setDataCadastro(new Date());
					save(arquivo);
				}
			}
			
			gerarArquivoTodasClassificacoes(evento);
			
			processador.atualizaClassificacoesPublicacao(mapaClassificacoes);
			
			commitTransaction();
			
			enviarMensagemSucesso(evento, areas, usuarioLogado);
		} catch (Exception e) {
			rollbackTransaction();
			enviarMensagemErro(areas, getUsuarioLogado(), e);
			throw new Exception(e);
		} finally {
			deactivateSessionContext();
		}
	}
	
	private SucupiraTempFile montarArquivo(FaseEventoArea faseEventoArea, Collection<ClassificacaoVeiculo> classificacoes) throws Exception{
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"ISSN", "Título", "Estrato"});
		
		for(ClassificacaoVeiculo c : classificacoes){
			linhas.add(new String[]{
						c.getVeiculo().getIdentificador().getCodigo(),
						c.getVeiculo().getTitulo(),
						c.getEstrato().getSigla()
					});
		}
		
		return getArquivo(getNomeArquivo(faseEventoArea.getArea(), faseEventoArea.getEvento()), ".xlsx", linhas);
	}
	
	private String getNomeArquivo(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		String nome = new String();
		
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			nome = "classificações_publicadas_" + area.getNome().toLowerCase().trim();
			
			nome = StringUtil.replace(nome, " ", "_");
			
			if(nome.contains("_/_"))
				nome = StringUtil.replace(nome, "_/_", "_");
			else if(nome.contains("/"))
				nome = StringUtil.replace(nome, "/", "_");
			
			nome = StringUtil.replace(nome, ":", "_");
			nome = StringUtil.remove(nome, ",");
			
			nome += "_" + evento.getDescricaoAnos();
			
			nome += "_";
			
			nome = StringUtil.normaliza(nome);
		}
		
		return nome;
	}
	
	private SucupiraTempFile getArquivo(String nomeArquivo, String extensao, List<String[]> linhas) throws Exception{
		
		SucupiraTempFile arquivo = new SucupiraTempFile(nomeArquivo, extensao);
		
//		HSSFWorkbook workbook = new HSSFWorkbook();
//		HSSFSheet firstSheet = workbook.createSheet("Relatorio");
		
		XSSFWorkbook wb = new XSSFWorkbook();
		XSSFSheet sheet = wb.createSheet("RelatorioQualis");
		    
		FileOutputStream os = new FileOutputStream(arquivo);
	    
	    int i = 0;
	    
	    for (String[] cd : linhas) {
//	    	HSSFRow row = firstSheet.createRow(i);
	    	XSSFRow r = sheet.createRow(i);
	    		for(int j =0; j < cd.length; j++) {	    			
	    			r.createCell(j).setCellValue(cd[j]);
	    		}
	    	i++;
	    }
	    
	    wb.write(os);
	    os.flush();
	    os.close();
		
		return arquivo;
	}
	
	private void gerarArquivoTodasClassificacoes(EventoClassificacao evento) throws IOException, Exception{
		ArquivoPublicoQualis arquivoClassificaoes = getDao(ArquivoPublicoQualisDao.class).findArquivoUnicoTodasClassificacoes(evento.getId());
		
		Arquivo documento = new Arquivo(montarArquivoTodasClassificacoes(evento));
		
		long idDocumento = service.inserirArquivo(documento, getUsuarioLogado().getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_PUBLICO_QUALIS);
		
		if(ValidatorUtil.isEmpty(arquivoClassificaoes)){
			arquivoClassificaoes = new ArquivoPublicoQualis();
			arquivoClassificaoes.setEvento(evento);
			arquivoClassificaoes.setArea(null);
			arquivoClassificaoes.setIdDocumento(idDocumento);
			arquivoClassificaoes.setDataCadastro(new Date());
			save(arquivoClassificaoes);
		}else{
			arquivoClassificaoes.setIdDocumento(idDocumento);
			getGenericDao().updateField(ArquivoPublicoQualis.class, arquivoClassificaoes.getId(), "idDocumento", idDocumento);
		}
	}
	
	private SucupiraTempFile montarArquivoTodasClassificacoes(EventoClassificacao evento) throws Exception{
		Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaTodasClassificacoes = getDao(ClassificacaoVeiculoDao.class).
				findClassificacoesGroupByFaseEventoAreaExcel(evento.getId(), getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao());
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"ISSN", "Título", "Área de Avaliação", "Estrato"});
		
		for(Entry<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> entry : mapaTodasClassificacoes.entrySet()){
			for(ClassificacaoVeiculo c: entry.getValue()){
				linhas.add(new String[]{
						c.getVeiculo().getIdentificador().getCodigo(),
						c.getVeiculo().getTitulo(),
						c.getFaseEvento().getArea().getNome(),
						c.getEstrato().getSigla()
					});
			}
		}
		
		return getArquivo("classificações_publicadas_todas_as_areas_avaliacao", ".xlsx", linhas);
	}
	
	private void enviarMensagemErro(Collection<AreaAvaliacao> areas, UsuarioSucupira usuario, Exception e) throws DAOException{
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"ocorreu um problema durante a geração de alguns arquivos na publicação do resultado do Qualis às . " + 
				StringUtil.formataHora(Calendar.getInstance().getTime());
		
		if(ValidatorUtil.isNotEmpty(areas)){
			conteudo += " para as seguintes áreas de avaliação:<br><br>";
			for(AreaAvaliacao a : areas)
				conteudo += a.getNome().toUpperCase() + "<br>";
		}
		
		conteudo += "<br><br>==================================================================<br><br>" +
				"<p><b>Erro Ocorrido</b></p>";
		
		conteudo += e.toString()+"<br>";
		
		for(StackTraceElement ste : e.getStackTrace())
			conteudo += ste.toString()+"<br>";
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Arquivos de Publicação Qualis", conteudo);
		
		e.printStackTrace();
	}
	
	private void enviarMensagemSucesso(EventoClassificacao evento, Collection<AreaAvaliacao> areas, UsuarioSucupira usuario) throws DAOException{
		evento = getGenericDao().findByPrimaryKey(evento);
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"os arquivos de publicação de resultado do Qualis para o evento " + evento.getNome().toUpperCase() + " foram gerados com sucesso ";
		
		if(ValidatorUtil.isNotEmpty(areas)){
			conteudo += "para as seguintes áreas de avaliação:<br><br>";
			for(AreaAvaliacao a : areas)
				conteudo += a.getNome().toUpperCase() + "<br>";
		}
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Arquivos de Publicação Qualis", conteudo);
	}
	
	/**
	 * Ativa o contexto de sessão e seta o usuário logado na sessão
	 * @param usuario
	 */
	private void activateSessionContext(UsuarioSucupira usuario) {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		getInfoUsuario().newUsuario(usuario);
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	private void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}
	
	/**
	 * 
	 * @throws SystemException 
	 * @throws NotSupportedException 
	 */
	private void beginTransaction() throws SystemException, NotSupportedException {
		userTransaction.setTransactionTimeout(60*60);
		userTransaction.begin();
	}
	
	/**
	 * 
	 * @throws SystemException 
	 * @throws HeuristicRollbackException 
	 * @throws HeuristicMixedException 
	 * @throws RollbackException 
	 * @throws IllegalStateException 
	 * @throws SecurityException 
	 */
	private void commitTransaction() throws SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException {
		userTransaction.commit();
	}
	
	/**
	 * 
	 * @throws IllegalStateException
	 * @throws SecurityException
	 * @throws SystemException
	 */
	private void rollbackTransaction() throws IllegalStateException, SecurityException, SystemException {
		userTransaction.rollback();
	}
	
}