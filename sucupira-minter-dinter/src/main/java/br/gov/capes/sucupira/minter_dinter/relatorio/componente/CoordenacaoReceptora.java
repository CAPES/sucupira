package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;

public class CoordenacaoReceptora extends AbstractComponentSucupiraReport {

	private ProReitor proReitor;
	private CoordenadorMinterDinter coordenador;
	private InstituicaoEnsino iesReceptora;
	
	public CoordenacaoReceptora(ProReitor proReitor, CoordenadorMinterDinter coordenador, InstituicaoEnsino iesReceptora) {
		this.coordenador = coordenador;
		this.proReitor = proReitor;
		this.iesReceptora = iesReceptora;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		addTituloSecao("COORDENAÇÃO NA INSTITUIÇÃO RECEPTORA");
		
		if (ValidatorUtil.isNotEmpty(proReitor)){
			PessoaFisica pessoaProReitor = proReitor.getPessoaFisica();
			addSubTopicoSecao("PRÓ-REITOR");
			addTextoLabelConteudo(new String[]{"Tipo do Documento","Número do Documento"}, 
					new Object[]{pessoaProReitor.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(),pessoaProReitor.getDsIdentificadorRegistrado()});
			addTextoLabelConteudo(new String[]{"Nome","Data de Nascimento"}, 
					new Object[]{pessoaProReitor.getNmPessoa(),pessoaProReitor.getDtNascimento()});
			addTextoLabelConteudo(new String[]{"Sexo","Nacionalidade"}, new Object[]{pessoaProReitor.getDescricaoTpGenero(), pessoaProReitor.getPais().getNmPais()});
			addTextoLabelConteudo("E-mail Institucional", pessoaProReitor.getCorreioEletronico().getDsCorreioEletronico());
			
			addQuebraLinha();
		}
		
		if (ValidatorUtil.isNotEmpty(coordenador)){
			addSubTopicoSecao("COORDENADOR");
			addTextoLabelConteudo(new String[]{"Tipo do Documento","Número do Documento"}, 
					new Object[]{coordenador.getTipoIdentificador(),coordenador.getIdentificador()});
			addTextoLabelConteudo(new String[]{"Nome","Data de Nascimento"}, 
					new Object[]{coordenador.getNome(),coordenador.getDataNascimento()});
			addTextoLabelConteudo(new String[]{"Sexo","Nacionalidade"}, 
					new Object[]{coordenador.getGenero(), coordenador.getNacionalidade()});
			addTextoLabelConteudo(new String[]{"E-mail Institucional","Cargo/Função:"}, 
					new Object[]{coordenador.getEmail(), coordenador.getTipoCargo().getDenominacao()});
			
			if (!ValidatorUtil.isEmpty(coordenador.getAbreviaturas())){
				Object[] abreviaturas = new Object[coordenador.getAbreviaturas().size()];
				for (int i = 0 ; i < coordenador.getAbreviaturas().size() ; i++){
					abreviaturas[i] = coordenador.getAbreviaturas().get(i);
				}
				addTextoNegrito("Abreviaturas:");
				addListaTexto(abreviaturas);
			} else
				addTextoLabelConteudo("Abreviaturas", "-");
					
			addQuebraLinha();
		}
		
		if (ValidatorUtil.isNotEmpty(iesReceptora)){
			addSubTopicoSecao("Endereço/Contato do Programa Receptora");
			addTextoLabelConteudo("Logradouro", iesReceptora.getEnderecoFisico().getDescricao());
			addTextoLabelConteudo(new String[]{"Complemento","CEP"}, 
					new Object[]{iesReceptora.getEnderecoFisico().getDsComplemento(),iesReceptora.getEnderecoFisico().getNrCepFormatado()});
			addTextoLabelConteudo(new String[]{"Município","UF"}, 
					new Object[]{iesReceptora.getEnderecoFisico().getMunicipio().getNmMunicipio(), iesReceptora.getEnderecoFisico().getMunicipio().getUf().getSgUf()} );
			
			if (iesReceptora.getTelefone() != null){
				addTextoLabelConteudo("Telefone", iesReceptora.getTelefone().getDescricao() 
						+ (ValidatorUtil.isNotEmpty(iesReceptora.getTelefone().getDsRamal()) ? " Ramal: "+iesReceptora.getTelefone().getDsRamal() : ""));
			} else {
				addTextoLabelConteudo("Telefone", "-");
			}
			
		}
		
		addQuebraPagina();

	}

}
