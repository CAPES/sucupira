package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

@Entity
@Table(name="ENQUETE_COLETA", schema="PPG_ONLINE")
public class EnqueteColeta implements PersistDBLog{
	
	public static final String PERGUNTA_ENQUETE = "Observamos que não foram enviados os dados do coleta deste(s) programa(s), " +
			"no calendário <strong>%s</strong>. Para que possamos aprimorar o processo de desenvolvimento do sistema, por gentileza, " +
			"indique uma dentre as opções abaixo para justificar o envio não realizado:";
	
	public static final String TEXTO_AGRADECIMENTO = "Acusamos o recebimento dos dados do coleta do(s) calendário(s) <strong>%s</strong>. <br><br>" +
			"Para eventuais dúvidas e contribuições, por gentileza <a href='%s' target='_blank' >clique aqui</a> para maiores informações. <br><br>" +
			"Agradecemos a sua dedicação, colocando-nos à disposiçao para demais esclarecimentos. <br><br>" +
			"<p align='right'>Equipe de Suporte - Plataforma Sucupira.</p>";
	
	public static final String RESPOSTA_1 = "Não compreendi as mensagens de erros ou avisos apresentadas pela ferramenta de verificação de pendências, inviabilizando as correções necessárias.";
	public static final String RESPOSTA_2 = "Ocorreram mensagens de OPS! durante o preenchimento dos dados na plataforma, inviabilizando a correção ou preenchimento das informações.";
	public static final String RESPOSTA_3 = "Havia muitos erros para serem corrigidos em pouco tempo hábil.";
	public static final String RESPOSTA_4 = "Fatores pessoais me impediram de preencher corretamente os dados na plataforma.";
	public static final String RESPOSTA_5 = "Este programa está desativado ou em processo de desativação.";
	public static final String RESPOSTA_6 = "Já realizei o envio dos dados no calendário anterior, não havendo alterações a serem feitas.";
	public static final String RESPOSTA_7 = "Outro motivo não relacionado acima.";
	
	public static final String RESPOSTA_OK = "O programa envio os dados do coleta.";
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_ENQUETE_COLETA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ENQUETE_COLETA")
	private long id;
	
	@ManyToOne
	@JoinColumn(name="ID_CLIENTELA_DETALHE_PERIODO")
	private ClientelaDetalhePeriodo clientelaDetalhe;
	
	@ManyToOne
	@JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	@Column(name="DH_CADASTRO")
	private Date dataCadastro;
	
	@Lob
	@Column(name="TX_RESPOSTA")
	private String resposta;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public static List<String> ALTERNATIVAS;
	
	static {
		ALTERNATIVAS = new ArrayList<String>();
		ALTERNATIVAS.add(RESPOSTA_1);
		ALTERNATIVAS.add(RESPOSTA_2);
		ALTERNATIVAS.add(RESPOSTA_3);
		ALTERNATIVAS.add(RESPOSTA_4);
		ALTERNATIVAS.add(RESPOSTA_5);
		ALTERNATIVAS.add(RESPOSTA_6);
		ALTERNATIVAS.add(RESPOSTA_7);
	}
	
	public EnqueteColeta() {
		this.clientelaDetalhe = new ClientelaDetalhePeriodo();
		this.clientelaDetalhe.inicializaDados();
		this.programa = new Programa();
		this.programa.inicializarVariaveis();
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public ClientelaDetalhePeriodo getClientelaDetalhe() {
		return clientelaDetalhe;
	}

	public void setClientelaDetalhe(ClientelaDetalhePeriodo clientelaDetalhe) {
		this.clientelaDetalhe = clientelaDetalhe;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public String getResposta() {
		return resposta;
	}

	public void setResposta(String resposta) {
		this.resposta = resposta;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public boolean respostaNaoPertenceAsAlternativas(){
		return !ALTERNATIVAS.contains(this.resposta) && !RESPOSTA_OK.equals(this.resposta);
	}
	
}
