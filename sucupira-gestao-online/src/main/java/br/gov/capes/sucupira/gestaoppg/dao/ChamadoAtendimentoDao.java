package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.ChamadoAtendimento;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoChamado;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusChamado;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;

/**
 * DAO responsável por realizar consultas referentes aos chamados de atendimento
 * 
 * @author Jusabe Samuel
 *
 */

@Named
public class ChamadoAtendimentoDao extends GenericDao {

	/**
	 * Responsável por recuperar o próximo número do chamado de atendimento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public long getNextNumeroChamado(int ano) throws DAOException{
		String sql = "select max(nr_chamado_atendimento) from PPG_GESTAO.chamado_atendimento where an_chamado_atendimento = :ano";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		Long max = (long) 0;
		if (q.getSingleResult() != null)
			max = ((BigDecimal)q.getSingleResult()).longValue();
		
		return max + 1;
		
	}
	
	/**
	 * Consulta geral usada na listagem das chamadas de acordo com os filtros do formulário
	 * 
	 * @param idPessoaFisica
	 * @param assuntoFitro
	 * @param idTipoFitro
	 * @param dataInicialFitro
	 * @param dataFinalFitro
	 * @param idSituacaoFitro
	 * @param paginacao
	 * @return
	 */
	public List<ChamadoAtendimento> consultaGeral(long idPessoaFisica, String solicitanteFiltro, String assuntoFitro,
			long idTipoFitro, Date dataInicialFitro, Date dataFinalFitro,
			int idSituacaoFitro, PaginacaoListagem paginacao) {

		String select =	" SELECT chamado.id, chamado.assunto, primeiraSituacao.dataSituacao, " +
						" chamado.numero, chamado.ano, " +
						" pessoaFisica.id, pessoaFisica.nmPessoa, " +
						" tipo.id, tipo.nome, situacaoAtual.situacao ";
		
		String hql =	" FROM ChamadoAtendimento chamado, SituacaoChamado primeiraSituacao " +
						" JOIN primeiraSituacao.pessoaFisica pessoaFisica " +
						" JOIN chamado.situacaoAtual situacaoAtual " +
						" JOIN chamado.tipo tipo " +
						" WHERE situacaoAtual.situacao <> :sitCancelado " +
						" AND primeiraSituacao.chamado.id = chamado.id " +
						" AND primeiraSituacao.situacao = "+StatusChamado.ABERTO;
		
		if(idPessoaFisica > 0)
			hql += " AND pessoaFisica.id = :idPessoaFisica ";
		if(assuntoFitro != null && !assuntoFitro.equals(""))
			hql += " AND UPPER(chamado.assunto) LIKE :assuntoFitro ";
		if(solicitanteFiltro != null && !solicitanteFiltro.equals(""))
			hql += " AND UPPER(pessoaFisica.nmPessoa) LIKE :solicitanteFiltro ";
		if(idTipoFitro > 0)
			hql += " AND tipo.id = :idTipoFitro ";
		if(dataInicialFitro != null && dataFinalFitro != null)
			hql += " AND (trunc(primeiraSituacao.dataSituacao) BETWEEN :dataInicialFitro and :dataFinalFitro) ";
		if(idSituacaoFitro > 0)
			hql += " AND situacaoAtual.situacao = :idSituacaoFitro ";
		
		hql += " ORDER BY chamado.ano, chamado.numero DESC ";
		
		Query q = getEntityManager().createQuery(select+hql);

		q.setParameter("sitCancelado", StatusChamado.CANCELADO);
		if(idPessoaFisica > 0)
			q.setParameter("idPessoaFisica", idPessoaFisica);
		if(assuntoFitro != null && !assuntoFitro.equals(""))
			q.setParameter("assuntoFitro", "%"+assuntoFitro.toUpperCase()+"%");
		if(solicitanteFiltro != null && !solicitanteFiltro.equals(""))
			q.setParameter("solicitanteFiltro", "%"+solicitanteFiltro.toUpperCase()+"%");
		if(idTipoFitro > 0)
			q.setParameter("idTipoFitro", idTipoFitro);
		if(dataInicialFitro != null && dataFinalFitro != null){
			q.setParameter("dataInicialFitro", dataInicialFitro, TemporalType.DATE);
			q.setParameter("dataFinalFitro", dataFinalFitro, TemporalType.DATE);
		}
		if(idSituacaoFitro > 0)
			q.setParameter("idSituacaoFitro", idSituacaoFitro);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT chamado.id)  " + hql);
			
			count.setParameter("sitCancelado", StatusChamado.CANCELADO);
			if(idPessoaFisica > 0)
				count.setParameter("idPessoaFisica", idPessoaFisica);
			if(assuntoFitro != null && !assuntoFitro.equals(""))
				count.setParameter("assuntoFitro", "%"+assuntoFitro.toUpperCase()+"%");
			if(solicitanteFiltro != null && !solicitanteFiltro.equals(""))
				count.setParameter("solicitanteFiltro", "%"+solicitanteFiltro.toUpperCase()+"%");
			if(idTipoFitro > 0)
				count.setParameter("idTipoFitro", idTipoFitro);
			if(dataInicialFitro != null && dataFinalFitro != null){
				count.setParameter("dataInicialFitro", dataInicialFitro);
				count.setParameter("dataFinalFitro", dataFinalFitro);
			}
			if(idSituacaoFitro > 0)
				count.setParameter("idSituacaoFitro", idSituacaoFitro);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<ChamadoAtendimento> chamados = new ArrayList<ChamadoAtendimento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ChamadoAtendimento c = new ChamadoAtendimento();
			c.setTipo(new TipoChamado());
			c.setSituacaoAtual(new SituacaoChamado());
			c.setPrimeiraSituacao(new SituacaoChamado());
			c.getPrimeiraSituacao().setPessoaFisica(new PessoaFisica());
			
			c.setId((Long)obj[i++]);
			c.setAssunto((String)obj[i++]);
			c.getPrimeiraSituacao().setDataSituacao((Date)obj[i++]);
			c.setNumero((Long)obj[i++]);
			c.setAno((Integer)obj[i++]);
			
			c.getPrimeiraSituacao().getPessoaFisica().setId((Long)obj[i++]);
			c.getPrimeiraSituacao().getPessoaFisica().setNmPessoa((String)obj[i++]);
			
			c.getTipo().setId((Long)obj[i++]);
			c.getTipo().setNome((String)obj[i++]);
			c.getSituacaoAtual().setSituacao((Integer)obj[i++]);
			
			chamados.add(c);
		}
		
		return chamados;
	}

	/**
	 * Retorna a primeira movimentação de um chamado
	 * 
	 * @param idChamado
	 * @return
	 */
	public SituacaoChamado findPrimeiraSituacao(long idChamado){
		String hql = 	" SELECT situacao.id, situacao.descricao, situacao.dataSituacao, " +
						" situacao.idDocumento, pessoaFisica.id, pessoaFisica.nmPessoa " +
						" FROM SituacaoChamado situacao " +
						" JOIN situacao.pessoaFisica pessoaFisica " +
						" JOIN situacao.chamado chamado " +
						" WHERE chamado.id = :idChamado " +
						" ORDER BY situacao.id ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idChamado", idChamado);
		
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SituacaoChamado s = new SituacaoChamado();
			s.setPessoaFisica(new PessoaFisica());
			
			s.setId((Long)obj[i++]);
			s.setDescricao((String)obj[i++]);
			s.setDataSituacao((Date)obj[i++]);
			
			Object idDoc = obj[i++];
			s.setIdDocumento(idDoc == null ? null : (Long)idDoc);
			
			s.getPessoaFisica().setId((Long)obj[i++]);
			s.getPessoaFisica().setNmPessoa((String)obj[i++]);
			
			return s;
		}
		
		return null;
	}
	
	/**
	 * Retorna o chamado de atendimento baseado na pessoa, assunto e tipo
	 * 
	 * @param idPessoaFisica
	 * @param assunto
	 * @param idTipo
	 * @return
	 */
	public ChamadoAtendimento findByPessoaAssuntoTipo(long idPessoaFisica, String assunto, long idTipo){
		String hql = 	" SELECT DISTINCT c.id, c.assunto " +
						" FROM ChamadoAtendimento c, SituacaoChamado primeiraSituacao " +
						" JOIN primeiraSituacao.pessoaFisica pessoaFisica " +
						" JOIN primeiraSituacao.chamado chamadoPrimeira " +
						" JOIN c.situacaoAtual situacaoAtual " +
						" JOIN c.tipo tipo " +
						" WHERE c.assunto = :assunto " +
						" AND tipo.id = :idTipo " +
						" AND pessoaFisica.id = :idPessoaFisica " +
						" AND situacaoAtual.situacao <> :situacaoCancelado " +
						" AND chamadoPrimeira.id = c.id " +
						" AND primeiraSituacao.situacao = "+StatusChamado.ABERTO;
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("assunto", assunto);
		q.setParameter("idTipo", idTipo);
		q.setParameter("idPessoaFisica", idPessoaFisica);
		q.setParameter("situacaoCancelado", StatusChamado.CANCELADO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i =0;
			
			ChamadoAtendimento c = new ChamadoAtendimento();
			c.setId((Long)obj[i++]);
			c.setAssunto((String)obj[i++]);
			
			return c;
		}
		
		return null;
	}
}
