package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;

public class CoordenacaoPromotora extends AbstractComponentSucupiraReport {

	private ProReitor proReitor;
	private CoordenadorMinterDinter coordenador;
	private ProgramaInstituicaoEnsino programaIes;
	
	public CoordenacaoPromotora(ProReitor proReitor, CoordenadorMinterDinter coordenador, ProgramaInstituicaoEnsino programaIes) {
		this.coordenador = coordenador;
		this.proReitor = proReitor;
		this.programaIes = programaIes;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		
		setDocument(report);
		addTituloSecao("COORDENAÇÃO NA INSTITUIÇÃO PROMOTORA");
		
		if (ValidatorUtil.isNotEmpty(proReitor)){
			addSubTopicoSecao("PRÓ-REITOR");
			PessoaFisica pessoaProReitor = proReitor.getPessoaFisica();
			addTextoLabelConteudo(new String[]{"Tipo do Documento","Número do Documento"}, 
					new Object[]{pessoaProReitor.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(),pessoaProReitor.getDsIdentificadorRegistrado()});
			addTextoLabelConteudo(new String[]{"Nome","Data de Nascimento"}, 
					new Object[]{pessoaProReitor.getNmPessoa(),pessoaProReitor.getDtNascimento()});
			addTextoLabelConteudo(new String[]{"Sexo","Nacionalidade"}, new Object[]{pessoaProReitor.getDescricaoTpGenero(), pessoaProReitor.getPais().getNmPais()});
			addTextoLabelConteudo("E-mail Institucional", pessoaProReitor.getCorreioEletronico().getDsCorreioEletronico());

			addQuebraLinha();
		}
		
		PessoaFisica pessoaCoordenador = (PessoaFisica) coordenador.getPessoa();
		addSubTopicoSecao("COORDENADOR DO PROJETO");
		addTextoLabelConteudo(new String[]{"Tipo do Documento","Número do Documento"}, 
				new Object[]{pessoaCoordenador.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(),pessoaCoordenador.getDsIdentificadorRegistrado()});
		addTextoLabelConteudo(new String[]{"Nome","Data de Nascimento"}, 
				new Object[]{pessoaCoordenador.getNmPessoa(),pessoaCoordenador.getDtNascimento()});
		addTextoLabelConteudo(new String[]{"Sexo","Nacionalidade"}, 
				new Object[]{pessoaCoordenador.getDescricaoTpGenero(), pessoaCoordenador.getPais().getNmPais()});
		addTextoLabelConteudo(new String[]{"E-mail Institucional","Cargo/Função:"}, 
				new Object[]{pessoaCoordenador.getCorreioEletronico().getDsCorreioEletronico(), coordenador.getTipoCargo().getDenominacao()});
		
		
		if (!ValidatorUtil.isEmpty(pessoaCoordenador.getNomesAbreviados())){
			Object[] abreviaturas = new Object[pessoaCoordenador.getNomesAbreviados().size()];
			for (int i = 0 ; i < pessoaCoordenador.getNomesAbreviados().size() ; i++){
				abreviaturas[i] = pessoaCoordenador.getNomesAbreviados().get(i).getNmAbreviadoAbnt();
			}
			addTextoNegrito("Abreviaturas:");
			addListaTexto(abreviaturas);
		} else
			addTextoLabelConteudo("Abreviaturas", "-");

		addQuebraLinha();
		
		if (ValidatorUtil.isNotEmpty(programaIes)){
			addSubTopicoSecao("Endereço/Contato do Programa Promotor");
			addTextoLabelConteudo("Logradouro", programaIes.getEnderecoFisico().getDescricao());
			addTextoLabelConteudo(new String[]{"Complemento","CEP"}, 
					new Object[]{programaIes.getComplemento(),programaIes.getCep()});
			addTextoLabelConteudo(new String[]{"Município","UF"}, 
					new Object[]{programaIes.getMunicipio().getNmMunicipio(), programaIes.getMunicipio().getUf().getSgUf()} );
			
			if (programaIes.getProgramaInstituicaoEnsinoTelefone() != null){
				Object[] telefones = new Object[programaIes.getProgramaInstituicaoEnsinoTelefone().size()];
				
				for (int i = 0 ; i < programaIes.getProgramaInstituicaoEnsinoTelefone().size() ; i++){
					if (ValidatorUtil.isNotEmpty(programaIes.getProgramaInstituicaoEnsinoTelefone().get(i).getRamal())) {
						telefones[i] = programaIes.getProgramaInstituicaoEnsinoTelefone().get(i).getNumeroFormatado() 
							+ " Ramal: " + programaIes.getProgramaInstituicaoEnsinoTelefone().get(i).getRamal();
					} else {
						telefones[i] = programaIes.getProgramaInstituicaoEnsinoTelefone().get(i).getNumeroFormatado();
					}
						
				}
				
				addTextoNegrito("Telefone: ");
				addListaTexto(telefones);
			} else {
				addTextoLabelConteudo("Telefone", "-");
			}
			
		}
		
		addQuebraPagina();

	}

}
