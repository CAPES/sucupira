package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa qual o tipo de documento vai ser usado
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="TIPO_DOCUMENTO",schema="CORPORATIVO")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoDocumento implements PersistDB{

	/** Documento anexado a uma porataria */
	public static final long ATO_NORMATIVO = 61;
		
	/** Representa a foto de identificação do usuário logado */
	public static final long FOTO_IDENTIFICACAO_PESSOA = 113;
	
	/** Representa os diferentes tipos de arquivos que são anexados nas solicitações pelo coordenador de programa */
	public static final long ARQUIVO_ANEXO_SOLICITACAO = 121;
	
	/** Representa os diferentes tipos de arquivos que são anexados nos chamados de atendimento */
	public static final long ARQUIVO_ANEXO_CHAMADO = 120;
	
	/** Representa os diferentes tipos de arquivos que são anexados para representar o regimento da IES na proposta de cursos novos */
	public static final long REGIMENTO_IES = 114;
	
	/** Representa os diferentes tipos de arquivos que são anexados para representar o regulamento de curso na proposta de cursos novos */
	public static final long REGIMENTO_REGULAMENTO_CURSO = 115;
	
	/** Representa os diferentes tipos de arquivos que são anexados para representar a autorização da criação do curso na proposta de cursos novos */
	public static final long AUTORIZACAO_CRIACAO_CURSO = 116;
	
	/** Representa os diferentes tipos de arquivos que são anexados para representar a autorização de todas as IES na proposta de cursos novos */
	public static final long AUTORIZACAO_TODAS_IES = 117;
	
	/** Representa os diferentes tipos de arquivos que são anexados para representar outros documentos na proposta de cursos novos */
	public static final long OUTROS_DOCUMENTOS_PROPOSTA = 118;
	
	/** Tipo de arquivo que representa o credenciamento institucional para oferta de cursos EaD */
	public static final long CREDENCIAMENTO_IES_EAD = 540;
	
	/** Representa os diferentes tipos de arquivos que são anexados para representar os trabalhos de conclusão (dissertação e tese) do programa */
	public static final long DOCUMENTOS_TRABALHO_CONCLUSAO = 139;
	
	/** Representa os arquivos que correspondem ao manual do coleta */
	public static final long MANUAL_COLETA = 163;
	
	/** Representa os arquivos que correspondem ao manual de Outro Tipo */
	public static final long MANUAL_OUTROS = 162;
	
	/** Representa os arquivos que correspondem ao manual da proposta de cursos novos */
	public static final long MANUAL_APCN = 161;
	
	/** Representa os arquivos que correspondem as propostas Minter/Dinter */
	public static final long DOCUMENTO_MINTER_DINTER = 164;
	
	/** Representa o documento para análise técnica de cursos novos */
	public static final long ANALISE_TECNICA_CURSOS_NOVOS = 175;
	
	public static final long RECONSIDERACAO_CURSOS_NOVOS = 169;
	
	public static final long RECONSIDERACAO_MINTER_DINTER = 170;
	
	/** Documento anexado ao minter/dinter */
	public static final long DOC_MINTER_DINTER = 180;
	
	/** Documento anexado a um curso */
	public static final long DOCUMENTO_CURSO = 181;
	
	public static final long CRITERIOS_AVALIACAO_QUALIS = 183;
	
	public static final long ARQUIVO_CLASSIFICACAO_QUALIS = 184;
	
	/** Carta de encaminhamento do Projeto minter/dinter */
	public static final long CARTA_ENCAMINHAMENTO_MINTER_DINTER = 193;
	
	/** Compromisso da instituição promotora */
	public static final long COMPROMISSO_IES_PROMOTORA_MITNER_DINTER = 194;
	
	/** Compromisso da instituição receptora */
	public static final long COMPROMISSO_IES_RECEPTORA_MINTER_DINTER = 195;
	
	/** Detalhamento do plano acadêmico no projeto minter/dinter */
	public static final long DETALHAMENTO_PLANO_ACADEMICO_MINTER_DINTER = 196;
	
	/** Documento firmado entre receptora e promotora */
	public static final long DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER = 197;
	
	/** Outros documentos do projeto minter/dinter */
	public static final long OUTRO_MINTER_DINTER_1 = 198;
	
	/** Outros documentos do projeto minter/dinter */
	public static final long OUTRO_MINTER_DINTER_2 = 199;
	
	/** Outros documentos do projeto minter/dinter */
	public static final long OUTRO_MINTER_DINTER_3 = 200;

	/** Tipo de documento utilizado para confirmar o cancelamento de um curso*/
	public static final long CANCELAMENTO_PROPOSTA_APCN = 224;
	
	/** Tipo de documento utilizado na analise de diligências com prazo de resposta expirados*/
	public static final long DILIGENCIA_APCN_OUTROS_DOCUMENTOS = 225;
	
	public static final long ARQUIVO_PUBLICO_QUALIS = 227;
	
	public static final long ARQUIVO_CLASSIFICACAO_QUALIS_DAV = 342;
	
	/** Tipo de documento utilizado para identificar os relatórios de área de avaliação */
	public static final long RELATORIO_AVALIACAO_AREA = 343;
	
	/** Tipo de documento utilizado para identificar uma solicitação de reconsideração */
	public static final long RECONSIDERACAO_AVALIACAO_PROGRAMA = 232;
	
	/** Tipo de documento utilizado para identificar uma solicitação de recurso para avaliacao de programa */
	public static final long RECURSO_INSTANCIA_SUPERIOR_PPG = 605;
	
	/** Tipo de documento utilizado para identificar uma solicitação de recurso para avaliacao de programa */
	public static final long RECURSO_INSTANCIA_SUPERIOR_APCN = 606;
	
	/** Representa os documentos referentes a produção artística */
	public static final long PRODUCAO_ARTISTICA = 485;
	
	/** Representa os documentos referentes a produção bibliografica */
	public static final long PRODUCAO_BIBLIOGRAFICA = 486;
	
	/** Representa os documentos referentes a produção tecnica */
	public static final long PRODUCAO_TECNICA = 487;
	
	/** Tipos utilizados na solicitação de recurso da avaliação */
	public static final long OFICIO_SOLICITACAO_REVISAO_NOTA = 508;
	public static final long PARECER_ADMISSIBILIDADE = 509;
	public static final long PARECER_COMISSAO_ASSESSORA = 510;
	public static final long PARECER_LEGALIDADE = 511;
	public static final long PARECER_FINAL_MERITO = 512;
	public static final long OUTRO_DOCUMENTO = 249;
	
	public static final long ANEXO = 119;
	
	public static final long INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER = 541;
	
	public static final long PLANO_DESENVOLVIMENTO_INSTITUICIONAL = 550;
	
	public static final long DILIGENCIA_TECNICA_PCI = 630;
	
	public static final long JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO = 631;
	
	public static final long CURRICULO_COORDENADOR_RECEPTORA = 777;
	
	public static final long DOCUMENTO_LIBERACAO_ALUNOS = 778;
	
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_TIPO_DOCUMENTO")
	private long id;
	
	/** Nome do tipo do documento */
	@Column(name="NM_TIPO_DOCUMENTO")
	private String nome;
	
	/** Prefixo do documento */
	@Column(name="TP_PREFIXO_DOCUMENTO", columnDefinition = "char")
	private String prefixoDocumento;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public TipoDocumento(){
		
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 */
	public TipoDocumento(long id){
		this.id = id;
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

	public String getPrefixoDocumento() {
		return prefixoDocumento;
	}

	public void setPrefixoDocumento(String prefixoDocumento) {
		this.prefixoDocumento = prefixoDocumento;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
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
		TipoDocumento other = (TipoDocumento) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
}
