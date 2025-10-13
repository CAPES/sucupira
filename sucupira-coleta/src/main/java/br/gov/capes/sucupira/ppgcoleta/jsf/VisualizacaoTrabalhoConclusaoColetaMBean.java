package br.gov.capes.sucupira.ppgcoleta.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.Collection;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosIndicacaoDestaqueDao;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacaoTcc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.DadosIndicacaoDestaqueDto;

/**
 * Responsável por visualizar os dados dos Trabalhos de Conclusão já enviados pelo coleta.
 * 
 * @author Gabriel Rodrigues
 *
 */
@Named
@ViewScoped
public class VisualizacaoTrabalhoConclusaoColetaMBean extends ProgramaIesMBean<AddPrograma>{
	
	/** Responsável pelas consultas referente ao envio do coleta */
	@Inject
	private EnvioColetaDao envioColetaDao;
	
	/** Representa as operações referentes ao Arquivo */
	@Inject
	protected ArquivoMBean arquivoMBean;
	
	/** Representa os principais dados do autor do trabalho de conclusão */
	private AddAutorProducao autorTcc;
	
	/** Representa os principais dados do orientador do trabalho de conclusão */
	private AddOrientacaoTcc orientadorTcc;
	
	/** Representa um conjunto com os principais dados do financiador de produção intelectual */
	private Collection<AddFinanciadorProducao> financiadoresProducao;
	
	/** Representa um conjunto com os principais dados dos membros da banca avaliadora de 
	 * uma produção intelectual */
	private Collection<AddBancaProducao> bancaProducao;

	/** Representa as produções associadas ao trabalho de conclusão */
	private List<AddTrabalhoProducao> producoresAssociadasTrabalho;
	
	/** Representa os principais dados de produção intelectual e trabalho de conclusão */
	private AddProducao producao;
	
	/** Representa o objeto do arquivo a ser baixado */
	private Arquivo arquivo;
	
	private DadosIndicacaoDestaqueDto dadosIndicacaoDestaque;
	
	public void visualizar() throws DAOException, ServicoDocumentosException {
		Long idTrabalho = getParameterLong("idTrabalho");
		
		if (isExisteParametro("idTrabalho"))
			getGenericDao().checkExitencia(AddProducao.class, idTrabalho);
		
		iniciarConversacao();
		
		if (isExisteParametro("idIndicacao")) {
			long idIndicacao = getParameterLong("idIndicacao");
			dadosIndicacaoDestaque = getDao(DadosIndicacaoDestaqueDao.class).findIndicacaoProducaoById(idIndicacao);
			idTrabalho = dadosIndicacaoDestaque.getIdAddProducao();
		}
		
		producao = envioColetaDao.findByPrimaryKey(AddProducao.class, idTrabalho);
		
		autorTcc = envioColetaDao.findByExactField(AddAutorProducao.class, "addProducao.id", producao.getId());
		orientadorTcc = envioColetaDao.findByExactField(AddOrientacaoTcc.class, "addProducao.id", producao.getId());
		
		financiadoresProducao = envioColetaDao.findByField(AddFinanciadorProducao.class, "addProducao.id", producao.getId());
		bancaProducao = envioColetaDao.findByField(AddBancaProducao.class, "addProducao.id", producao.getId());
		producoresAssociadasTrabalho = envioColetaDao.findByField(AddTrabalhoProducao.class, "addTrabalhoConclusao.id", producao.getId());
		
		Long idArquivo = producao.getIdArquivo();
		if(!isEmpty(idArquivo)) {
			arquivo = arquivoMBean.getArquivo(idArquivo);
		}
	}

	public AddAutorProducao getAutorTcc() {
		return autorTcc;
	}

	public void setAutorTcc(AddAutorProducao autorTcc) {
		this.autorTcc = autorTcc;
	}

	public AddOrientacaoTcc getOrientadorTcc() {
		return orientadorTcc;
	}

	public void setOrientadorTcc(AddOrientacaoTcc orientadorTcc) {
		this.orientadorTcc = orientadorTcc;
	}

	public Collection<AddFinanciadorProducao> getFinanciadoresProducao() {
		return financiadoresProducao;
	}

	public void setFinanciadoresProducao(
			Collection<AddFinanciadorProducao> financiadoresProducao) {
		this.financiadoresProducao = financiadoresProducao;
	}

	public Collection<AddBancaProducao> getBancaProducao() {
		return bancaProducao;
	}

	public void setBancaProducao(Collection<AddBancaProducao> bancaProducao) {
		this.bancaProducao = bancaProducao;
	}

	public List<AddTrabalhoProducao> getProducoresAssociadasTrabalho() {
		return producoresAssociadasTrabalho;
	}

	public void setProducoresAssociadasTrabalho(
			List<AddTrabalhoProducao> producoresAssociadasTrabalho) {
		this.producoresAssociadasTrabalho = producoresAssociadasTrabalho;
	}

	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public DadosIndicacaoDestaqueDto getDadosIndicacaoDestaque() {
		return dadosIndicacaoDestaque;
	}

	public void setDadosIndicacaoDestaque(DadosIndicacaoDestaqueDto dadosIndicacaoDestaque) {
		this.dadosIndicacaoDestaque = dadosIndicacaoDestaque;
	}

}
