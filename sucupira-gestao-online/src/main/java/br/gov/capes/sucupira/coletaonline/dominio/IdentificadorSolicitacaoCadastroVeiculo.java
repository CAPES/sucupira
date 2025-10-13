package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Entidade que representa a solicitação realizada pelo coordenador para o cadastro do veículo
 * 
 * @author Bernardo Souza
 *
 */
@Entity
@Table(name="identificador_sol_cad_veiculo", schema="ppg_online")
public class IdentificadorSolicitacaoCadastroVeiculo implements PersistDBLog, ICloneable<IdentificadorSolicitacaoCadastroVeiculo> {
		
		/** Identificador da entidade */
		@Id
		@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_SOL_CADASTRO_VEICULO", allocationSize = 1)
		@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
		@Column(name="ID_IDENTIFICADOR_SOLICITACAO")
		private long id;
		
		
		@Column(name="id_tipo_identificador_veiculo")
		private Long idTipoIdentificadorVeiculo;		
		
		@Transient
		private TipoIdentificadorVeiculoPublicacaoAdapter tipoIdentificadorVeiculo;
		
		/** Representa o tipo de produção */
		@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
		@JoinColumn(name="ID_TP_PRODUCAO_QUALIS", referencedColumnName="id_tipo_producao")
		private TipoProducaoQualis tipoProducaoQualis;
		
		/** Representa a solicitação de cadastro do veículo */
		@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
		@JoinColumn(name="ID_SOL_CADASTRO_VEICULO")
		private SolicitacaoCadastroVeiculo solicitacaoCadastroVeiculo;
		
		/** Representa os documentos associados ao coordenador */
		@Column(name="cd_identificador_registrado")
		private String cdIdentificadorRegistrado;
		
		/** Data e Hora da ultima alteração feita na entidade*/
		@Column(name="dh_ultima_alteracao")
		private Date dhUltimaAlteracao;
		
		/** Usuário que fez ultima alteração na entidade*/
		@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
		private String dsUsuarioUltimaAlteracao;
		
		/** Transient que representa o sub tipo de produção */
		@Transient
		private SubtipoProducao subtipo;

		public IdentificadorSolicitacaoCadastroVeiculo() {
			tipoIdentificadorVeiculo = FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao();
		}
		
		@Override
		public IdentificadorSolicitacaoCadastroVeiculo clone(){
			IdentificadorSolicitacaoCadastroVeiculo identificador = CloneUtil.clone(this);
			identificador.solicitacaoCadastroVeiculo = CloneUtil.clone(this.solicitacaoCadastroVeiculo);
			identificador.tipoIdentificadorVeiculo = CloneUtil.clone(this.tipoIdentificadorVeiculo);
			identificador.tipoProducaoQualis = CloneUtil.cloneCloneable(this.tipoProducaoQualis);
			identificador.subtipo = CloneUtil.cloneCloneable(this.subtipo);
			return identificador;
		}

		public long getId() {
			return id;
		}

		public void setId(long id) {
			this.id = id;
		}

		public SolicitacaoCadastroVeiculo getSolicitacaoCadastroVeiculo() {
			return solicitacaoCadastroVeiculo;
		}

		public void setSolicitacaoCadastroVeiculo(SolicitacaoCadastroVeiculo solicitacaoCadastroVeiculo) {
			this.solicitacaoCadastroVeiculo = solicitacaoCadastroVeiculo;
		}

		public TipoIdentificadorVeiculoPublicacaoAdapter getTipoIdentificadorVeiculo() {
			return tipoIdentificadorVeiculo;
		}

		public void setTipoIdentificadorVeiculo(TipoIdentificadorVeiculoPublicacaoAdapter tipoIdentificadorVeiculo) {
			this.tipoIdentificadorVeiculo = tipoIdentificadorVeiculo;
		}

		public String getCdIdentificadorRegistrado() {
			return cdIdentificadorRegistrado;
		}

		public void setCdIdentificadorRegistrado(String cdIdentificadorRegistrado) {
			this.cdIdentificadorRegistrado = cdIdentificadorRegistrado;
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

		public SubtipoProducao getSubtipo() {
			return subtipo;
		}

		public void setSubtipo(SubtipoProducao subtipo) {
			this.subtipo = subtipo;
		}

		public TipoProducaoQualis getTipoProducaoQualis() {
			return tipoProducaoQualis;
		}

		public void setTipoProducaoQualis(TipoProducaoQualis tipoProducaoQualis) {
			this.tipoProducaoQualis = tipoProducaoQualis;
		}

		public Long getIdTipoIdentificadorVeiculo() {
			return idTipoIdentificadorVeiculo;
		}

		public void setIdTipoIdentificadorVeiculo(Long idTipoIdentificadorVeiculo) {
			this.idTipoIdentificadorVeiculo = idTipoIdentificadorVeiculo;
		}
		
		
		
		
		
		
}
