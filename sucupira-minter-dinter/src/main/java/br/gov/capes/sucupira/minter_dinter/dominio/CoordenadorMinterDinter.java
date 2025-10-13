package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;

@SuppressWarnings("serial")
@Entity
@Table(name="COORDENADOR_MINTER_DINTER", schema="PPG_MINTER_DINTER")
public class CoordenadorMinterDinter implements PersistDBLog {

	@Id
	@Column(name="ID_COORDENADOR_MINTER_DINTER")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_COORDENADOR_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	@ManyToOne
	@JoinColumn(name="ID_PROPOSTA_MINTER_DINTER")
	private PropostaMinterDinter projeto;
	
	@ManyToOne
	@JoinColumn(name="ID_TIPO_CARGO_COORDENADOR")
	private TipoCargoCoordenador tipoCargo;
	
	@ManyToOne
	@JoinColumn(name="ID_PESSOA")
	private Pessoa pessoa;
	
	@ManyToOne
	@JoinColumn(name="ID_PESSOA_FISICA_PRE")
	private PessoaFisicaPre pessoaFisicaPre;
	
	@Column(name="IN_COORDENADOR_PROMOTORA")
	private boolean coordenadorPromotora;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public CoordenadorMinterDinter() {
		
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProjeto() {
		return projeto;
	}

	public void setProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}

	public TipoCargoCoordenador getTipoCargo() {
		return tipoCargo;
	}

	public void setTipoCargo(TipoCargoCoordenador tipoCargo) {
		this.tipoCargo = tipoCargo;
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	public PessoaFisicaPre getPessoaFisicaPre() {
		return pessoaFisicaPre;
	}

	public void setPessoaFisicaPre(PessoaFisicaPre pessoaFisicaPre) {
		this.pessoaFisicaPre = pessoaFisicaPre;
	}

	public boolean isCoordenadorPromotora() {
		return coordenadorPromotora;
	}

	public void setCoordenadorPromotora(boolean coordenadorPromotora) {
		this.coordenadorPromotora = coordenadorPromotora;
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

	public String getNome(){
		if (pessoa != null)
			return pessoa.getNmPessoa();
		else if (pessoaFisicaPre != null)
			return pessoaFisicaPre.getNome();
		
		return "";
	}
	
	public String getTipoIdentificador(){
		if (pessoa != null)
			return pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDescricao();
		else if (pessoaFisicaPre != null)
			return pessoaFisicaPre.getIdentificador().getTipo().getDescricao();
		
		return "";
	}
	
	public String getIdentificador(){
		if (pessoa != null)
			return pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado();
		else if (pessoaFisicaPre != null)
			return pessoaFisicaPre.getIdentificador().getNumero();
		
		return "";
	}
	
	public String getDataNascimento(){
		if (pessoa != null && pessoa instanceof PessoaFisica)
			return CalendarUtil.formatDate(((PessoaFisica) pessoa).getDtNascimento());
		else if (pessoaFisicaPre != null)
			return CalendarUtil.formatDate(pessoaFisicaPre.getDtNascimento());
		
		return "";
	}
	
	public String getGenero(){
		if (pessoa != null && pessoa instanceof PessoaFisica)
			return ((PessoaFisica) pessoa).getDescricaoTpGenero();
		else if (pessoaFisicaPre != null)
			return pessoaFisicaPre.getDescricaoGenero();
		
		return "";
	}
	
	public String getNacionalidade(){
		if (pessoa != null)
			return pessoa.getPais().getNmPais();
		else if (pessoaFisicaPre != null)
			return pessoaFisicaPre.getPais().getNmPais();
		
		return "";
	}
	
	public String getEmail(){
		if (pessoa != null)
			return pessoa.getCorreioEletronico().getDsCorreioEletronico();
		else if (pessoaFisicaPre != null)
			return pessoaFisicaPre.getCorreioEletronico().getDsCorreioEletronico();
		
		return "";
	}
	
	public List<String> getAbreviaturas(){
		List<String> abreviaturas = new ArrayList<String>();
		if (pessoa != null && pessoa instanceof PessoaFisica){
			if (ValidatorUtil.isNotEmpty(((PessoaFisica) pessoa).getNomesAbreviados()))
				for (NomeAbnt nome : ((PessoaFisica) pessoa).getNomesAbreviados())
					abreviaturas.add((nome.isPrincipal() ? nome.getNmAbreviadoAbnt()+" (Principal)" : nome.getNmAbreviadoAbnt()));
			
		} else if (pessoaFisicaPre != null) {
			if (ValidatorUtil.isNotEmpty(pessoaFisicaPre.getNomesAbreviados()))
				for (NomeAbntPre nome : pessoaFisicaPre.getNomesAbreviados())
					abreviaturas.add((nome.isNomeAbntPrincipal() ? nome.getNmAbreviadoAbnt()+" (Principal)" : nome.getNmAbreviadoAbnt()));
		}
		
		return abreviaturas;
	}
}
