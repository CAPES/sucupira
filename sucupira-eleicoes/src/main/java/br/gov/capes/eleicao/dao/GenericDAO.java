package br.gov.capes.eleicao.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.eleicao.dominio.Elegivel;
import br.gov.capes.eleicao.dominio.Eleitor;

public class GenericDAO extends GenericDao {

	private List<Eleitor>  eleitores;
	private List<Elegivel> elegiveis;
	
	private static final String SQL = " SELECT distinct pessoa.id_pessoa, pessoa.nm_pessoa , ir.DS_IDENTIFICADOR_REGISTRADO " +
			 " FROM ppg_online.docente_categoria categoria " + 
			 " JOIN ppg_online.docente docente ON categoria.id_docente=docente.id_docente " +  
			 " JOIN ppg_gestao.programa_instituicao_ensino pies ON docente.id_programa_instituicao_ensino=pies.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			 " JOIN corporativo.relacionamento_pessoa relpessoa ON docente.id_relacionamento=relpessoa.id_relacionamento " + 
			 " JOIN corporativo.papel_pessoa papelpessoa ON relpessoa.id_sub_papel = papelpessoa.id_papel_pessoa " + 
			 " JOIN corporativo.pessoa pessoa ON papelpessoa.id_pessoa=pessoa.id_pessoa " +
             " JOIN corporativo.identificador_registrado ir on (ir.ID_PESSOA = pessoa.ID_PESSOA and ir.ID_TIPO_IDENTIFICADOR = 1) " +
			 " LEFT JOIN corporativo.vinculo_emprego vinculo ON (vinculo.id_relacionamento = relpessoa.id_relacionamento AND vinculo.id_programa_snpg = pies.id_programa) " +  
			 " WHERE categoria.dt_Fim IS NULL " +  
			 " AND pies.ID_PROGRAMA in (174,175) " +
             "  order by pies.ID_PROGRAMA; ";

	public void build(){
		
		this.eleitores = new ArrayList<>();
		this.elegiveis = new ArrayList<>();
		
		Query query = getEntityManager().createNativeQuery(SQL);
		List<Object[]> resultList = query.getResultList();
		for(Object[] obj : resultList){
			
			int i = 0;
			Long id =  (Long) obj[i++];
			String nome =  (String) obj[i++];
			String cpf =  (String) obj[i++];
			
			PessoaFisica pessoaFisica = new PessoaFisica(id);
			pessoaFisica.setNmPessoa(nome);
			IdentificadorRegistrado identificadorRegistrado = new IdentificadorRegistrado();
			identificadorRegistrado.setNumeroIdentificadorRegistrado(cpf);
			pessoaFisica.setIdentificadoresRegistrados(Arrays.asList(identificadorRegistrado));
			
			Eleitor eleitor = new Eleitor();
			eleitor.setPessoa(pessoaFisica);
			Elegivel elegivel = new Elegivel();
			elegivel.setPessoa(pessoaFisica);
		}
		
	}

	public List<Eleitor> getEleitores() {
		return eleitores;
	}

	public void setEleitores(List<Eleitor> eleitores) {
		this.eleitores = eleitores;
	}

	public List<Elegivel> getElegiveis() {
		return elegiveis;
	}

	public void setElegiveis(List<Elegivel> elegiveis) {
		this.elegiveis = elegiveis;
	}
}
