package br.gov.capes.sucupira.qualis.negocio;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.qualis.dao.ArquivoPublicoQualisDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dominio.ArquivoPublicoQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorArquivoPublico extends ProcessadorSucupira{
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados*/
	@Inject
	private EnvioArquivoService service;
	
	@Resource
	private UserTransaction tx;
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void gerarArquivoClassificacao(EventoClassificacao evento, Collection<AreaAvaliacao> areas, UsuarioSucupira usuario) throws Exception{
		try {
			sessionContext.associate(new HashMap<String, Object>());
			sessionContext.activate();
			
			tx.setTransactionTimeout(60*60);
			tx.begin();
			
			getInfoUsuario().newUsuario(usuario);
			
			Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaClassificacoes = getDao(ClassificacaoVeiculoDao.class).findClassificacoesGroupByFaseEventoArea(evento.getId(), areas);
			Map<AreaAvaliacao, ArquivoPublicoQualis> mapaArquivosExistentes = getDao(ArquivoPublicoQualisDao.class).findArquivosGroupByArea(evento.getId(), areas);
			
			for(Entry<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> entry : mapaClassificacoes.entrySet()){
				
				Arquivo documento = new Arquivo(montarArquivo(entry.getKey(), entry.getValue()));
				
				long idDocumento = service.inserirArquivo(documento, getUsuarioLogado().getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_PUBLICO_QUALIS);
				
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
			
			tx.commit();
			
			enviarMensagemSucesso(evento, areas, usuario);
			
			sessionContext.deactivate();
		} catch (Exception e) {
			tx.rollback();
			
			enviarMensagemErro(areas, usuario, e);
			
			sessionContext.deactivate();
			
			throw new Exception(e);
		}
	}
	
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void gerarArquivoClassificacaoProducao(EventoClassificacao evento, Collection<AreaAvaliacao> areas, UsuarioSucupira usuario) throws Exception{
		try {
			sessionContext.associate(new HashMap<String, Object>());
			sessionContext.activate();
			
			tx.setTransactionTimeout(60*60);
			tx.begin();
			
			getInfoUsuario().newUsuario(usuario);
			
			Map<FaseEventoArea, ArrayList<ClassificacaoProducao>> mapaClassificacoes = getDao(ClassificacaoProducaoDao.class).findClassificacoesGroupByFaseEventoArea(evento.getId(), areas);
			Map<AreaAvaliacao, ArquivoPublicoQualis> mapaArquivosExistentes = getDao(ArquivoPublicoQualisDao.class).findArquivosGroupByArea(evento.getId(), areas);
			
			for(Entry<FaseEventoArea, ArrayList<ClassificacaoProducao>> entry : mapaClassificacoes.entrySet()){
				List<Long> idsProducao = new ArrayList<Long>();
				for(ClassificacaoProducao c: entry.getValue())
					idsProducao.add(c.getProducao().getId());				
				
				Map<Long, List<AddAutorProducao>> autores = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(idsProducao);
				for(ClassificacaoProducao c: entry.getValue()){
					c.getProducao().setAutores(new ArrayList<AddAutorProducao>());
					c.getProducao().setAutores(autores.get(c.getProducao().getId()));
				}
								
			}
			
			for(Entry<FaseEventoArea, ArrayList<ClassificacaoProducao>> entry : mapaClassificacoes.entrySet()){
											
				
				Arquivo documento = new Arquivo(montarArquivoProducao(entry.getKey(), entry.getValue()));
				
				long idDocumento = service.inserirArquivo(documento, getUsuarioLogado().getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_PUBLICO_QUALIS);
				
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
			
			gerarArquivoTodasClassificacoesProducao(evento);
			
			tx.commit();
			
			enviarMensagemSucesso(evento, areas, usuario);
			
			sessionContext.deactivate();
		} catch (Exception e) {
			e.printStackTrace();
			tx.rollback();
			
			enviarMensagemErro(areas, usuario, e);
			
			sessionContext.deactivate();
			
			throw new Exception(e);
		}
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
	
	private void gerarArquivoTodasClassificacoesProducao(EventoClassificacao evento) throws IOException, Exception{
		ArquivoPublicoQualis arquivoClassificaoes = getDao(ArquivoPublicoQualisDao.class).findArquivoUnicoTodasClassificacoes(evento.getId());
		
		Arquivo documento = new Arquivo(montarArquivoTodasClassificacoesProducao(evento));
		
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
	
	private SucupiraTempFile montarArquivo(FaseEventoArea faseEventoArea, Collection<ClassificacaoVeiculo> classificacoes) throws Exception{
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"ISSN", "Título", "Estrato"});
		
		for(ClassificacaoVeiculo c : classificacoes){
			linhas.add(new String[]{
						c.getIssn(),
						c.getTituloVeiculo(),
						c.getEstrato().getSigla()
					});
		}
		
		return getArquivo(getNomeArquivo(faseEventoArea.getArea(), faseEventoArea.getEvento()), ".xls", linhas);
	}
	
	private SucupiraTempFile montarArquivoProducao(FaseEventoArea faseEventoArea, Collection<ClassificacaoProducao> classificacoes) throws Exception{
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Código do PPG", "Nome do PPG", "Sigla da IES", "Área de Avaliação", "Título", "Tipo de Produção", "Subtipo de Produção", "Ano", "Estrato"});
		//linhas.add(new String[]{"Título", "Típo de Produção","Subtipo de Produção", "Ano", "Estrato","Código do PPG", "Nome do PPG","Sigla da IES"});
		for(ClassificacaoProducao c : classificacoes){
			String autores = new String();
			if(ValidatorUtil.isNotEmpty(c.getProducao().getAutores())){				
				for(AddAutorProducao a : c.getProducao().getAutores()){
					autores += a.getNome() + ", ";
				}
			}
			
			linhas.add(new String[]{
					//Novos campos
					c.getProducao().getAddPrograma().getCodigoPrograma(),
					c.getProducao().getAddPrograma().getNomePrograma(),
					c.getProducao().getAddProgramaIes().getSiglaIes(),
					//Fim Campos Novos
					c.getProducao().getNome(),
					c.getProducao().getTipoProducao(),
					c.getProducao().getSubtipoProducao(),
					CalendarUtil.getAno(c.getProducao().getDataProducao()).toString(),
					c.getEstrato().getSigla()
					});
		}
		
		return getArquivo(getNomeArquivo(faseEventoArea.getArea(), faseEventoArea.getEvento()), ".xls", linhas);
	}
	
	private SucupiraTempFile montarArquivoTodasClassificacoes(EventoClassificacao evento) throws Exception{
		Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaTodasClassificacoes = getDao(ClassificacaoVeiculoDao.class).
				findClassificacoesGroupByFaseEventoArea(evento.getId(), getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao());
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"ISSN", "Título", "Área de Avaliação", "Estrato"});
		
		for(Entry<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> entry : mapaTodasClassificacoes.entrySet()){
			for(ClassificacaoVeiculo c: entry.getValue()){
				linhas.add(new String[]{
						c.getIssn(),
						c.getTituloVeiculo(),
						c.getFaseEvento().getArea().getNome(),
						c.getEstrato().getSigla()
					});
			}
		}
		
		return getArquivo("classificações_publicadas_todas_as_areas_avaliacao", ".xls", linhas);
	}
	
	private SucupiraTempFile montarArquivoTodasClassificacoesProducao(EventoClassificacao evento) throws Exception{
		Map<FaseEventoArea, ArrayList<ClassificacaoProducao>> mapaTodasClassificacoes = getDao(ClassificacaoProducaoDao.class).findClassificacoesGroupByFaseEventoArea(evento.getId(), getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao());
		
		for(Entry<FaseEventoArea, ArrayList<ClassificacaoProducao>> entry : mapaTodasClassificacoes.entrySet()){
			List<Long> idsProducao = new ArrayList<Long>();
			for(ClassificacaoProducao c: entry.getValue())
				idsProducao.add(c.getProducao().getId());				
			
			Map<Long, List<AddAutorProducao>> autores = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(idsProducao);
			for(ClassificacaoProducao c: entry.getValue()){
				c.getProducao().setAutores(new ArrayList<AddAutorProducao>());
				c.getProducao().setAutores(autores.get(c.getProducao().getId()));				
			}
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Código do PPG", "Nome do PPG", "Sigla da IES", "Área de Avaliação", "Título", "Tipo de Produção", "Subtipo de Produção", "Ano", "Estrato"});
//		linhas.add(new String[]{"Área de Avaliação","Título","Tipo de Produção", "Subtipo de Produção", "Ano", "Estrato" , "Código do PPG", "Nome do PPG","Sigla da IES"});
		
		for(Entry<FaseEventoArea, ArrayList<ClassificacaoProducao>> entry : mapaTodasClassificacoes.entrySet()){
			for(ClassificacaoProducao c: entry.getValue()){
				String autores = new String();
				if(ValidatorUtil.isNotEmpty(c.getProducao().getAutores())){
					for(AddAutorProducao a : c.getProducao().getAutores()){
						autores += a.getNome() + ", ";				
					}
				}
				
				
				linhas.add(new String[]{
						//Novos campos
						c.getProducao().getAddPrograma().getCodigoPrograma(),
						c.getProducao().getAddPrograma().getNomePrograma(),
						c.getProducao().getAddProgramaIes().getSiglaIes(),
						//Fim campos novos
						c.getFaseEvento().getArea().getNome(),
						c.getProducao().getNome(),
						c.getProducao().getTipoProducao(),
						c.getProducao().getSubtipoProducao(),
						CalendarUtil.getAno(c.getProducao().getDataProducao()).toString(),												
						c.getEstrato().getSigla()
					});
			}
		}
		
		return getArquivo("classificações_publicadas_todas_as_areas_avaliacao", ".xls", linhas);
	}
	
	private SucupiraTempFile getArquivo(String nomeArquivo, String extensao, List<String[]> linhas) throws Exception{
		
		SucupiraTempFile arquivo = new SucupiraTempFile(nomeArquivo, extensao);
		
		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet firstSheet = workbook.createSheet("Relatorio");
		    
		FileOutputStream os = new FileOutputStream(arquivo);
	    
	    int i = 0;
	    
	    for (String[] cd : linhas) {
	    	HSSFRow row = firstSheet.createRow(i);
	    		for(int j =0; j < cd.length; j++) {	    			
	    			row.createCell(j).setCellValue(cd[j]);
	    		}
	    	i++;
	    }
	    
	    workbook.write(os);
	    os.flush();
	    os.close();
		
		return arquivo;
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
	
	private void enviarMensagemSucesso(EventoClassificacao evento, Collection<AreaAvaliacao> areas, UsuarioSucupira usuario) throws DAOException{
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"os arquivos de publicação de resultado do Qualis para o evento " + evento.getNome().toUpperCase() + " foram gerados com sucesso ";
		
		if(ValidatorUtil.isNotEmpty(areas)){
			conteudo += "para as seguintes áreas de avaliação:<br><br>";
			for(AreaAvaliacao a : areas)
				conteudo += a.getNome().toUpperCase() + "<br>";
		}
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Arquivos de Publicação Qualis", conteudo);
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
	
}