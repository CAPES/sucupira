package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoDocumento;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/** Responsável por gerenciar as situações de discentes. */

@Named
@SessionScoped
public class GerenciarSituaçõesDiscenteMBean extends SucupiraMBean<Discente> implements Serializable, ComponenteFileUploadListener {
	
	private static final long serialVersionUID = 8018550249248705479L;

	public final static String TRANSACAO = "coletaOnline.consultaGeral.discente";
	
	public final static String FORM_GERENCIAR_SITUACOES = "/coleta_online/consultaGeralDiscente/formGerenciarSituacoesDiscente";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralDiscente/listaConsultaGeralDiscente";
	
	private List<DiscenteSituacaoCurso> situacoesDiscenteRemovidas;
	
	private UploadedFile uploadedFile;
	
	private List<DiscenteSituacaoDocumento> anexos;
	
	@EJB
	private ProcessadorDiscente processador;
	
	@PostConstruct
	public void init() {
		obj = new Discente();
		
		situacoesDiscenteRemovidas = new ArrayList<DiscenteSituacaoCurso>();
		anexos = new ArrayList<DiscenteSituacaoDocumento>();
		uploadedFile = null;
	}
	
	public String preAlterar(long idDiscente) throws DAOException{
		
		getGenericDao().checkExitencia(Discente.class, idDiscente);
		obj = getDao(DiscenteDao.class).findByPrimaryKey(Discente.class, idDiscente);
		obj.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(idDiscente));
		obj.setAssociacoesDiscente(getDao(DiscenteIesDao.class).findAllByDiscente(idDiscente));
		obj.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
		obj.setArquivos(getGenericDao().findByField(DiscenteSituacaoDocumento.class, "discente", idDiscente));

		return redirect(FORM_GERENCIAR_SITUACOES);
	}
	
	public String removerSituacao(DiscenteSituacaoCurso situacao) {
		
		if(obj.getHistoricoSituacao().size() == 1) {
			addMensagemErro("Discente não pode ficar sem situação.");
			situacoesDiscenteRemovidas = new ArrayList<>();
			return null;
		}
		
		List<DiscenteSituacaoCurso> situacoes = new ArrayList<>();
		situacoes = (List<DiscenteSituacaoCurso>) CloneUtil.clone(obj.getHistoricoSituacao());
		for(int i = 0; i < situacoes.size(); i++) {
			if(situacao.getId() == situacoes.get(i).getId()) {
				situacoesDiscenteRemovidas.add(obj.getHistoricoSituacao().get(i));
				obj.getHistoricoSituacao().remove(i);
				break;
			}
		}
		
		return "";
	}

	@Override
	public void adicionaAnexo() {
		
		if(uploadedFile == null) {
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return;
		}
		
		try {
			Arquivo arquivo = new Arquivo(uploadedFile);
			if (!validaAnexo(arquivo))
				return;
			
			DiscenteSituacaoDocumento dsc = new DiscenteSituacaoDocumento();
			dsc.setArquivo(arquivo);
			dsc.getArquivo().setTipo(TipoDocumento.OUTRO_DOCUMENTO);
			dsc.setTipo(TipoDocumento.OUTRO_DOCUMENTO);
			dsc.setDiscente(obj.getId());
			anexos.add(dsc);
			
			uploadedFile = null;
		}catch (Exception e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}
	}
	
	private boolean validaAnexo(Arquivo arquivo) {
		try {
			
			if (arquivo.isEmpty()){
				addMensagemErro("É necessário informar um arquivo para enviar.");
				return false;
			}
			
			ListaMensagens erroAnexo = new ListaMensagens();
			
			if (arquivo.getTamanho() > ArquivoUtil.mbyteToByte(DiscenteSituacaoDocumento.TAMANHO_MAXIMO_ANEXO_MB))
				erroAnexo.addErro("Não é possível enviar um arquivo cujo tamanho seja superior a %d MB.",DiscenteSituacaoDocumento.TAMANHO_MAXIMO_ANEXO_MB);
			
			if (!DiscenteSituacaoDocumento.EXTENSAO_VALIDAS.contains(arquivo.getExtensao().toLowerCase()))
				erroAnexo.addErro("Não é possível anexar o arquivo. Extensão inválida.");
			
			for ( int i = 0; i < anexos.size(); i++){
				if (anexos.get(i).getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())){
					erroAnexo.addErro("O arquivo já foi anexado anteriormente.");
					break;
				}
			}
			
			if (!erroAnexo.isEmpty()){
				addMensagens(erroAnexo);
				return false;
			}
			
		} catch (Exception e1) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e1.printStackTrace();
			return false;
		}
		
		return true;
	}

	@Override
	public void removeAnexo(EntidadeArquivo a) {
		
		if (a.getId() != 0) {
			anexos.remove(a);
			return;
		}
		
		for (int i = 0; i < anexos.size(); i++) {
			if(anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
		
	}

	@Override
	public List<? extends EntidadeArquivo> getAnexos() {
		return anexos;
	}

	@Override
	public UploadedFile getUploadedFile() {
		return this.uploadedFile;
	}

	@Override
	public void setUploadedFile(UploadedFile uploaded) {
		this.uploadedFile = uploaded;
		
	}
	
	public String alterar() throws Exception {
		
		checkTransacao(TRANSACAO);
		
		if(!validaAlteracao())
			return null;
		
		obj.setSituacaoAtual(obj.getHistoricoSituacao().get(0));
		obj.setHistoricoSituacoesRemovidas(situacoesDiscenteRemovidas);
		
		if(ValidatorUtil.isNotEmpty(anexos)) {
			anexarArquivos();
		}
			
		processador.removerSituacaoDiscente(obj);
		
		obj = new Discente();
		situacoesDiscenteRemovidas = new ArrayList<DiscenteSituacaoCurso>();
		anexos = new ArrayList<>();
		finalizarConversacao();

		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO,"Situação");
		
		return redirect(LISTAGEM);
		
	}

	private void anexarArquivos() {
		
		long situacao = 0; 
		if(anexos.size() == situacoesDiscenteRemovidas.size()) {
			for(int i = 0; i < situacoesDiscenteRemovidas.size(); i++) {
				anexos.get(i).setSituacao(situacoesDiscenteRemovidas.get(i).getDiscenteSituacao().getId());
			}
		} else {
			Iterator<DiscenteSituacaoCurso> situacoes = situacoesDiscenteRemovidas.iterator();
			for(DiscenteSituacaoDocumento a : anexos) {
				if(situacoes.hasNext()) {
					DiscenteSituacaoCurso dsc = situacoes.next();
					situacao = dsc.getDiscenteSituacao().getId();
					a.setSituacao(situacao);
				}else {
					a.setSituacao(situacao);
				}
			}
		}
		
		obj.setArquivos(anexos);
	}

	private boolean validaAlteracao() {
	
		Collections.reverse(obj.getHistoricoSituacao()); 
		DiscenteSituacaoCurso primeiraSituacao = obj.getHistoricoSituacao().get(0);
		
		if(ValidatorUtil.isEmpty(situacoesDiscenteRemovidas)) {
			addMensagemErro("É necessário excluir alguma situação para realizar a alteração!");
			Collections.reverse(obj.getHistoricoSituacao()); 
			return false;
		}
			
		if(primeiraSituacao.getDiscenteSituacao().isSaida()) {
			addMensagemErro("A primeira situação do Discente não pode ser de saída!");
			situacoesDiscenteRemovidas = new ArrayList<>();
			Collections.reverse(obj.getHistoricoSituacao()); 
			obj.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(obj.getId()));
			return false;
		}
	
		for (int i =0; i < obj.getHistoricoSituacao().size(); i++) {
			if(i + 1 < obj.getHistoricoSituacao().size()) {
				if(obj.getHistoricoSituacao().get(i).isEntrada() && obj.getHistoricoSituacao().get(i + 1).isEntrada()) {
					addMensagemErro("O discente não pode ter duas situações de entrada consecutivas");
					Collections.reverse(obj.getHistoricoSituacao()); 
					obj.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(obj.getId()));
					situacoesDiscenteRemovidas = new ArrayList<>();
					return false;
				}
				
				if(obj.getHistoricoSituacao().get(i).isSaida() && obj.getHistoricoSituacao().get(i + 1).isSaida()) {
					addMensagemErro("O discente não pode ter duas situações de saída consecutivas");
					Collections.reverse(obj.getHistoricoSituacao()); 
					obj.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(obj.getId()));
					situacoesDiscenteRemovidas = new ArrayList<>();
					return false;
				}
			}
		}
	
		for (int i =0; i < obj.getHistoricoSituacao().size(); i++) {
			if(i + 1 < obj.getHistoricoSituacao().size()) {
				if(obj.getHistoricoSituacao().get(i).getDataCadastro().after(obj.getHistoricoSituacao().get(i + 1).getDataCadastro())) {
					addMensagemErro("Verifique a ordem temporal das situações");
					obj.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(obj.getId()));
					Collections.reverse(obj.getHistoricoSituacao()); 
					situacoesDiscenteRemovidas = new ArrayList<>();
					return false;
				}
			}
		}
		
		Collections.reverse(obj.getHistoricoSituacao());
		return true;
	}

	public String cancelar() {
		return redirect(LISTAGEM);
	}
}
