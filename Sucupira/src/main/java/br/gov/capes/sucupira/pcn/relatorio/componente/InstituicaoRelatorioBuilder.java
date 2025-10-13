package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;

/**
 * Entidade responsável pela criação da estrutura de relatório  referente a instituição
 * 
 * @author Taeko Elias
 *
 */
public class InstituicaoRelatorioBuilder extends AbstractComponentSucupiraReport{

	/** Representa as colunas do relatório */
	private String[] colunas;
	
	private List<PropostaInstituicaoEnsino> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 */
	public InstituicaoRelatorioBuilder(List<PropostaInstituicaoEnsino> conteudo) {
		this.conteudo = conteudo;
		colunas = new String[]{"siglaNome","iesPrincipal","municipio","uf","url","email","telefone"};
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTabela("INSTITUIÇÃO(ÕES) PARTICIPANTE(S)", 
					new String[]{"Sigla/Nome","IES Principal?","Município","UF","URL","E-mail","Telefone/Fax"},
					getDadosPreenchimentoIes());
		
		addTabela("IDENTIFICAÇÃO DO(S) DIRIGENTE(S)", 
					new String[]{"Sigla IES","Cargo","Nome", "E-mail Institucional"}, 
					getDadosPreenchimentoDirigentes());
		
		addQuebraPagina();
		
	}

	private List<Object[]> getDadosPreenchimentoIes() {

		List<Object[]> dados = new ArrayList<Object[]>();
		
		for(PropostaInstituicaoEnsino propIes : conteudo){
			
			String siglaNome = "-";
			String iesPrincipal = "-";
			String municipio = "-";
			String uf = "-";
			String url = "-";
			String email = "-";
			String telefones = "-";
			
			String sigla = ValidatorUtil.isNotEmpty(propIes.getInstituicao().getSgInstituicaoEnsino()) ? propIes.getInstituicao().getSgInstituicaoEnsino() : "-";
			
			siglaNome = sigla+"/"+propIes.getInstituicao().getNmPessoa();
			iesPrincipal = propIes.isPrincipal() ? "SIM" : "NÃO";
			
			if (ValidatorUtil.isNotEmpty(propIes.getEndereco()) &&ValidatorUtil.isNotEmpty(propIes.getEndereco().getMunicipio())){
				
				if (ValidatorUtil.isNotEmpty(propIes.getEndereco().getMunicipio().getNmMunicipio()))
					municipio = propIes.getEndereco().getMunicipio().getNmMunicipio();

				
				if (ValidatorUtil.isNotEmpty(propIes.getEndereco().getMunicipio().getUf())){
					if (propIes.getEndereco().getPais().isPaisBrasil())
						uf = propIes.getEndereco().getMunicipio().getUf().getSgUf();
					else
						uf = propIes.getEndereco().getMunicipio().getUf().getNmUf();
				}
			}
			
			url = propIes.getUrl()!=null ? propIes.getUrl().getDsUrl() : "-";
			email = propIes.getEmail()!=null ? propIes.getEmail().getDsCorreioEletronico() : "-";
			
			if (propIes.getInstituicao().getTelefone() != null)
				telefones = propIes.getInstituicao().getTelefone().getDescricao();
			
			dados.add(new Object[]{siglaNome,iesPrincipal,municipio,uf,url,email,telefones});
			
		}
		
		return dados;
	}

	private List<Object[]> getDadosPreenchimentoDirigentes() {
		
		List<Object[]> dados = new ArrayList<Object[]>();
		
		for(PropostaInstituicaoEnsino propIes : conteudo){
			
			String sigla = "-";
			String cargo = "-";
			String nome = "-";
			String emailInst = "-";

			sigla = ValidatorUtil.isNotEmpty(propIes.getInstituicao().getSgInstituicaoEnsino()) ? propIes.getInstituicao().getSgInstituicaoEnsino() : propIes.getInstituicao().getNmPessoa();
			
			if(propIes.isPrincipal()){
				
				cargo = "Coordenador(a) da Proposta";
				nome = propIes.getProposta().getPessoa().getNmPessoa();
				emailInst = propIes.getProposta().getPessoa().getCorreioEletronico()!=null ? propIes.getProposta().getPessoa().getCorreioEletronico().getDsCorreioEletronico() : "-";
				
				dados.add(new Object[]{sigla,cargo,nome,emailInst});
				
			}
				
			
			cargo = "Pró-Reitor(a)";
			nome = "-";
			emailInst = "-";
			if (ValidatorUtil.isNotEmpty(propIes.getProReitor())){
				nome = ValidatorUtil.isNotEmpty(propIes.getProReitor().getPessoa()) ? propIes.getProReitor().getPessoa().getNmPessoa() : "-";
				emailInst = propIes.getProReitor().getPessoa().getCorreioEletronico() != null ? propIes.getProReitor().getPessoa().getCorreioEletronico().getDsCorreioEletronico() : "-";
			}
			dados.add(new Object[]{sigla,cargo,nome,emailInst});
			
		}
		
		return dados;
	}
	
}
