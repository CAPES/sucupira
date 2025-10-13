package br.gov.capes.sucupira.qualis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.inject.Inject;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class QualisSaveUpdateBatchDao extends GenericDao{
	
	@Inject
	private Connection conexao;
	
	@AcessoPermitido
	public void saveClassificacoesVeiculo(List<ClassificacaoVeiculo> classificacoes) throws SQLException{
		PreparedStatement ps = null;
		
		try {
			ps = conexao.prepareStatement(
				"UPDATE ppg_qualis.classificacao_veiculo " +
				"SET id_estrato = ?, in_periodico = ? " +
				"WHERE id_classificacao_veiculo = ?");
			
			int i = 0;
			for(ClassificacaoVeiculo c : classificacoes){
				i++;
				
				if(ValidatorUtil.isEmpty(c.getEstrato()))
					ps.setNull(1,Types.NUMERIC);
				else
					ps.setLong(1,c.getEstrato().getId());
				
				ps.setBoolean(2,c.isPeriodico());
				ps.setLong(3,c.getId());
				
				ps.addBatch();
				
				if(i % 100 == 0){
					ps.executeBatch();
					i = 0;
				}
			}
			
			if(i > 0 && i < 100)
				ps.executeBatch();
		} finally {
			if(ps != null)
                ps.close();
		}
	}
	
	@AcessoPermitido
	public void save(List<ClassificacaoProducao> classificacoes) throws Exception{
		PreparedStatement ps = null;
		
		try {
			ps = conexao.prepareStatement("UPDATE ppg_qualis.classificacao_producao SET id_estrato = ? WHERE id_classificacao_producao = ?");

			conexao.setAutoCommit(false);
			
			int i = 0;
			for(ClassificacaoProducao c : classificacoes){
				i++;
				
				if(ValidatorUtil.isEmpty(c.getEstrato())){
					ps.setNull(1,Types.NUMERIC);
					ps.setLong(2,c.getId());
				}else{
					ps.setLong(1,c.getEstrato().getId());
					ps.setLong(2,c.getId());
				}
				
				ps.addBatch();
				
				if(i % 100 == 0){
					ps.executeBatch();
					i = 0;
				}
			}
			
			if(i > 0 && i < 100)
				ps.executeBatch();
			
			conexao.commit();
		} finally {
			if(ps != null)
                ps.close();
		}
	}
	
	@AcessoPermitido
	public void updateClassificacoesVeiculo(Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaClassificacoes) throws SQLException{
		PreparedStatement ps = null;
		
		try {
			ps = conexao.prepareStatement(
				"UPDATE ppg_qualis.classificacao_veiculo " +
				"SET ds_titulo_veiculo = ?, cd_identificador_veiculo = ? " +
				"WHERE id_classificacao_veiculo = ?");
			
			for(Entry<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> entry : mapaClassificacoes.entrySet()){
				int i = 0;
				for(ClassificacaoVeiculo c : entry.getValue()){
					i++;
					
					if(!c.getVeiculo().getTitulo().equals(c.getTituloVeiculo()) || (ValidatorUtil.isNotEmpty(c.getVeiculo().getIdentificador()) && !c.getVeiculo().getIdentificador().getCodigo().equals(c.getIssn()))){
						ps.setString(1,c.getVeiculo().getTitulo());
						
						if(ValidatorUtil.isEmpty(c.getVeiculo().getIdentificador()))
							ps.setNull(2,Types.VARCHAR);
						else
							ps.setString(2,c.getVeiculo().getIdentificador().getCodigo());
						
						ps.setLong(3,c.getId());
						
						ps.addBatch();
					}
					
					if(i % 100 == 0){
						ps.executeBatch();
						i = 0;
					}
				}
				
				if(i > 0 && i < 100)
					ps.executeBatch();
			}
		} finally {
			if(ps != null)
                ps.close();
		}
	}
	
}