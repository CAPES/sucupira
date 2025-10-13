package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.pcn.dao.PropostaConteudoMetadadoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaMetadado;

/**
 * MBean que responsável pela consulta geral referente a proposta de programa de 
 * pós-graduação
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaProgramaMBean extends AbstractPropostaMBean{

	private final static String PROPOSTA_PROGRAMA = "/public/proposta/propostaPrograma";

	/** Responsável em realizar as validações de regra de negócio referente a proposta
	 * de metadado */
	@EJB
	private ProcessadorPropostaMetadado processador;

	/** Representa os metadados de programa */
	private MetadadosPrograma metadado;

	/** Representa uma lista de conteúdos de metadados */
	private List<PropostaConteudoMetadado> conteudoMetadados;

	/**
	 * Construtor padrão
	 */
	public PropostaProgramaMBean(){
		reset();
	}

	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		if(ValidatorUtil.isEmpty(metadado)){
			metadado = new MetadadosPrograma();
			metadado.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
		}
	}

	@Override
	public String iniciar() throws DAOException{
		if(!isAtivo()){
			setAtivo(true);

			reset();

			metadado.setDetalhesMetadadoPrograma(getGenericDao().
					findByField(DetalheMetadadoPrograma.class, "metadadoPrograma.id", metadado.getId()));

			if(ValidatorUtil.isEmpty(conteudoMetadados))
				conteudoMetadados = getDao(PropostaConteudoMetadadoDao.class).
				findByPropostaMetadado(proposta.getId(), metadado.getId());

			if(ValidatorUtil.isEmpty(conteudoMetadados)){
				for(DetalheMetadadoPrograma detalhe : metadado.getDetalhesMetadadoPrograma()){
					PropostaConteudoMetadado p = new PropostaConteudoMetadado();
					p.setDetalhe(detalhe);
					p.setProposta(proposta);
					p.setConteudo(new String());
					conteudoMetadados.add(p);
				}
			}else{
				for(PropostaConteudoMetadado p : conteudoMetadados){
					if(p.getDetalhe().isInHabilitaConteudo()){
						if(!ValidatorUtil.isEmpty(p.getConteudo())) {
							if (p.getConteudo().equals("NÃO") || p.getConteudo().equals("  "))
								p.getDetalhe().setInRespostaSim(false);
							else
								p.getDetalhe().setInRespostaSim(true);
						}
					}
				}
			}
		}

		return redirect(PROPOSTA_PROGRAMA);
	}

	@Override
	public ListaMensagens validate() throws ArqException{
		return new ListaMensagens();
	}

	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.cadastrar(conteudoMetadados);

			return redirect(PROPOSTA_PROGRAMA);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}

	/**
	 * Método responsável pela exibição de descrição de metadados de programa
	 * 
	 * @param detalhe
	 * @return
	 */
	public boolean exibeDescricao(DetalheMetadadoPrograma detalhe){
		return detalhe.isInHabilitaConteudo() && detalhe.isInRespostaSim() && !ValidatorUtil.isEmpty(detalhe.getDescricao());
	}

	/**
	 * Método responsável por exibir o campo de texto referente ao metadados de programa
	 * 
	 * @param detalhe
	 * @return
	 */
	public boolean exibeCampoTexto(DetalheMetadadoPrograma detalhe){
		return !detalhe.isInHabilitaConteudo();
	}

	@Override
	public String getTitulo(){
		return titulo;
	}

	public MetadadosPrograma getMetadado() {
		return metadado;
	}

	public void setMetadado(MetadadosPrograma metadado) {
		this.metadado = metadado;
	}

	public List<PropostaConteudoMetadado> getConteudoMetadados() {
		return conteudoMetadados;
	}

	public void setConteudoMetadados(
			List<PropostaConteudoMetadado> conteudoMetadados) {
		this.conteudoMetadados = conteudoMetadados;
	}

}
