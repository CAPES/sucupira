package br.gov.capes.sucupira.coletaonline.producao.seletores.scheduler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.GZIPInputStream;

import javax.ejb.Lock;
import javax.ejb.LockType;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.sucupira.coletaonline.dominio.EventoDBLP;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

@Startup
@Singleton
public class EventosDBPLScheduler extends ProcessadorScheduler {
		
	private AtomicBoolean busy = new AtomicBoolean(false);
	
	@Inject
	private InfoUsuarioBean infoUsuarioBean;
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@Schedule(dayOfWeek = "Mon, Thu", hour = "3", minute = "0", persistent=false)
	@Lock(LockType.READ)
	public void atualizarEventos() throws DAOException, NegocioException {
		
		if (!busy.compareAndSet(false, true)) {
            return;
        }
		
		if(!verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ENVIO_EMAIL_NOTIFICACAO_CURSO))) {
			return;
		}

		sessionContext.associate(new HashMap<String, Object>());
		sessionContext.activate();
		
		Usuario u = new Usuario();
		u.setLogin("WEBSUCUPIRA");
		UsuarioSucupira us = new UsuarioSucupira(u);
		infoUsuarioBean.newUsuario(us);
		
		try {
			BufferedReader br = recuperarArquivo();

			String readed;
			
			boolean inKeyConf = false;
			Set<String> eventosArquivo = new HashSet<String>();
			
			while ((readed = br.readLine()) != null) {
				String linha = readed;
				
				if (linha.contains("key=\""))
					inKeyConf = linha.contains("key=\"conf/");
				
				if (inKeyConf && linha.contains("<booktitle>"))
					eventosArquivo.add(linha.replace("<booktitle>", "").replace("</booktitle>", ""));
			}
			
			List<EventoDBLP> eventosBanco = buscarEventosBanco();
			
			br.close();
					
			List<EventoDBLP> eventosAdicionados = new ArrayList<EventoDBLP>();
			
			for (String nome : eventosArquivo) {
				if (!nomeNaLista(nome, eventosBanco) && !nomeNaLista(nome, eventosAdicionados)) {
					EventoDBLP e = new EventoDBLP(nome);
					e.setAtivo(true);
					
					eventosAdicionados.add(e);
				}
			}
					
			save(eventosAdicionados);
		} catch (IOException e) {
			
			e.printStackTrace();
		} finally {
			busy.set(false);
			sessionContext.invalidate();
            sessionContext.deactivate();
		}
		
		
	}
	
	public List<EventoDBLP> buscarEventosBanco(){
		
		return getGenericDao().getAll(EventoDBLP.class);
	}
	
	public BufferedReader recuperarArquivo() throws IOException {

		URL url = new URL(ParametroHelper.getInstance().getParametro(ParametrosGerais.URL_DBPL));
		InputStream fileInputStream = url.openStream();
		GZIPInputStream gzis = new GZIPInputStream(fileInputStream);
		InputStreamReader reader = new InputStreamReader(gzis);
		return new BufferedReader(reader);		
	}
	
	private boolean isNomesIguais(String a, String b) {
		return a.toUpperCase().trim().equals(b.toUpperCase().trim());
	}
	
	private boolean nomeNaLista(String nome, List<EventoDBLP> eventos) {
		
		for (EventoDBLP e : eventos) {
			if (isNomesIguais(nome, e.getNome()))
				return true;
		}
		
		return false;
	}

}
