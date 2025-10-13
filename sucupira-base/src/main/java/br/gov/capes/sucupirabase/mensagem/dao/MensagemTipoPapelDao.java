package br.gov.capes.sucupirabase.mensagem.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupirabase.mensagem.dominio.Mensagem;
import br.gov.capes.sucupirabase.mensagem.dominio.MensagemTipoPapel;

public class MensagemTipoPapelDao extends GenericDao {
	
	public List<Mensagem> findMensagensByTituloTipoPapel(String titulo, List<Long> listaIdsTipoPapel, Date dhInicio, Date dhFim, PaginacaoListagem paginacao, boolean msgVigente) throws DAOException {
		
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereTipoPapel = ValidatorUtil.isNotEmpty(listaIdsTipoPapel);
		boolean whereDhInicio = ValidatorUtil.isNotEmpty(dhInicio);
		boolean whereDhFim = ValidatorUtil.isNotEmpty(dhFim);
		boolean whereMsgVigente = msgVigente;
		
		String select = " SELECT m.ID_MENSAGEM, m.DS_TITULO, m.DS_MENSAGEM, m.DH_INICIO, m.DH_FIM, " +
				" mTP.ID_MENSAGEM_TIPO_PAPEL, mTP.ID_TP_PAPEL_PESSOA, tP.DS_TIPO_PAPEL ";
		
		String sql = " FROM PPG_INFORMACAO.MENSAGEM m " +
				" JOIN PPG_INFORMACAO.MENSAGEM_TIPO_PAPEL mTP ON mTP.ID_MENSAGEM = m.ID_MENSAGEM " +
				" JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tP ON tP.ID_TIPO_PAPEL = mTP.ID_TP_PAPEL_PESSOA " +
				" WHERE 1=1 ";
		
		if (whereTitulo)
			sql += " AND UPPER(m.DS_TITULO) LIKE :titulo ";
		
		if (whereTipoPapel)
			sql += " AND EXISTS (SELECT 1 FROM PPG_INFORMACAO.MENSAGEM_TIPO_PAPEL WHERE ID_MENSAGEM = m.ID_MENSAGEM AND " + SQLUtil.gerarStringIn("ID_TP_PAPEL_PESSOA", listaIdsTipoPapel) + " ) ";
		
		if (whereDhInicio)
			sql += " AND m.DH_INICIO <= :dhInicio ";
			
		if (whereDhFim)
			sql += " AND ( m.DH_FIM >= :dhFim OR m.DH_FIM IS NULL ) ";

		if(whereMsgVigente)
			sql += " AND ( m.DH_FIM >= sysdate OR m.DH_FIM is null ) ";

		sql += " ORDER BY m.DS_TITULO, tP.DS_TIPO_PAPEL ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (whereTitulo)
			q.setParameter("titulo", "%" + titulo.toUpperCase() + "%");
		
		if (whereDhInicio)
			q.setParameter("dhInicio", dhInicio);
		
		if (whereDhFim)
			q.setParameter("dhFim", dhFim);
		
		if (ValidatorUtil.isNotEmpty(paginacao)) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT m.ID_MENSAGEM) " + sql);
			
			if (whereTitulo)
				qCount.setParameter("titulo", "%" + titulo.toUpperCase() + "%");
			
			if (whereDhInicio)
				qCount.setParameter("dhInicio", dhInicio);
			
			if (whereDhFim)
				qCount.setParameter("dhFim", dhFim);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Mensagem> resultado = new ArrayList<Mensagem>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			Mensagem m = new Mensagem();
			m.setId(parseLong(obj[i++]));
			m.setTitulo(parseString(obj[i++]));
			m.setDescricao(parseString(obj[i++]));
			m.setDhInicio(parseDate(obj[i++]));
			m.setDhFim(parseDate(obj[i++]));
			
			MensagemTipoPapel mTP = new MensagemTipoPapel();
			mTP.setId(parseLong(obj[i++]));
			mTP.setTipoPapel(new TipoPapelPessoa());
			mTP.getTipoPapel().setId(parseLong(obj[i++]));
			mTP.getTipoPapel().setDescricao(parseString(obj[i++]));
			
			/* Como não existe o Tipo Papel CTC na base, é utilizado o Papel Representante Área 
			 * para referenciar o mesmo e por isso é trocado o nome */
			if (mTP.getTipoPapel().getId() == TipoPapelPessoa.REPRESENTANTE_AREA)
				mTP.getTipoPapel().setDescricao("CTC");
			
			mTP.setMensagem(m);
			
			m.setListaMTP(new ArrayList<MensagemTipoPapel>());
			m.getListaMTP().add(mTP);
			
			if (resultado.contains(m)) {
				if (!resultado.get(resultado.indexOf(m)).getListaMTP().contains(mTP))
					resultado.get(resultado.indexOf(m)).getListaMTP().add(mTP);
			} else
				resultado.add(m);
		}
		return resultado;
	}
	
	/**
	 * Método que busca todas as menmsagens que deve ser exibida para o usuário considerando a regra das restrições
	 * @param idTipoPapel
	 * @param idIesProReitor
	 * @param idProgramaCoordenador
	 * @param idAreaCoordenador
	 * @return
	 */
	public List<Mensagem> findMensagensAtualByTipoPapelRestricoes(Long idTipoPapel, Long idIesProReitor, Long idProgramaCoordenador, Long idAreaCoordenador){
		
		// true se o papel for algum que possa ter restrição
		boolean isPapelRestricao = idIesProReitor != null || idAreaCoordenador != null || idProgramaCoordenador != null;
		
		String sql = " SELECT DISTINCT (mensagem.ID_MENSAGEM), mensagem.DS_MENSAGEM " +
					 " FROM PPG_INFORMACAO.MENSAGEM mensagem " +
					 " JOIN PPG_INFORMACAO.MENSAGEM_TIPO_PAPEL mtp ON mtp.ID_MENSAGEM = mensagem.ID_MENSAGEM " +
					 " JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpp ON mtp.ID_TP_PAPEL_PESSOA = tpp.ID_TIPO_PAPEL " +
					 " LEFT JOIN PPG_INFORMACAO.RESTRICAO_MENSAGEM rest ON rest.ID_MENSAGEM_TIPO_PAPEL = mtp.ID_MENSAGEM_TIPO_PAPEL " +
					 " WHERE tpp.ID_TIPO_PAPEL = :idTipoPapel " +
					 " AND mensagem.DH_INICIO < :hoje AND (mensagem.DH_FIM is null OR mensagem.DH_FIM > :hoje) ";
			
		if (isPapelRestricao)
			sql += " AND (NOT EXISTS ( SELECT * FROM PPG_INFORMACAO.RESTRICAO_MENSAGEM WHERE ID_MENSAGEM_TIPO_PAPEL = mtp.ID_MENSAGEM_TIPO_PAPEL) ";
		
		if (idIesProReitor != null)
			sql +=	 " OR ( rest.ID_IES_PRO_REITOR = :idIesProReitor ) ";
		
		if (idProgramaCoordenador != null)
			sql +=	 " OR ( rest.ID_PROGRAMA_COORDENADOR = :idProgramaCoordenador ) ";
		
		if (idAreaCoordenador != null)
			sql +=	 " OR ( rest.ID_AREA_AVALIACAO_COORDENADOR = :idAreaCoordenador ) " ;
		
		if (isPapelRestricao)
			sql += " ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipoPapel", idTipoPapel);
		q.setParameter("hoje", new Date());
		
		if (idIesProReitor != null)
			q.setParameter("idIesProReitor", idIesProReitor);
		
		if (idProgramaCoordenador != null)
			q.setParameter("idProgramaCoordenador", idProgramaCoordenador);
		
		if (idAreaCoordenador != null)
			q.setParameter("idAreaCoordenador", idAreaCoordenador);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Mensagem> resultado = new ArrayList<Mensagem>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			Mensagem m = new Mensagem();
			m.setId(parseLong(obj[i++]));
			m.setDescricao(parseString(obj[i++]));
			
			resultado.add(m);
		}
		
		return resultado;
	}
	
	public Map<Long, String> findProgramasByMTP(long idMensagemTipoPapel){
		
		String sql = " SELECT prog.ID_PROGRAMA, prog.NM_PROGRAMA, prog.CD_PROGRAMA_PPG " + 
					 " FROM  PPG_INFORMACAO.RESTRICAO_MENSAGEM rest " + 
					 " JOIN PPG_GESTAO.PROGRAMA_PPG prog ON rest.ID_PROGRAMA_COORDENADOR = prog.ID_PROGRAMA " +
					 " WHERE rest.ID_MENSAGEM_TIPO_PAPEL = :idMtp ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idMtp", idMensagemTipoPapel);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, String> mapa = new HashMap<>();
		
		for (Object[] obj : lista) {
			
			Long idProg = parseLong(obj[0]);
			String nmProg = parseString(obj[1]);
			String cdProg = parseString(obj[2]);
			
			String descricaoProg = "";

			if( ValidatorUtil.isNotEmpty(nmProg) && ValidatorUtil.isNotEmpty(cdProg) )
				descricaoProg = nmProg + " (" + cdProg + ")";
			
			else if( ValidatorUtil.isNotEmpty(nmProg)  )
				descricaoProg = nmProg;
			
			else if( ValidatorUtil.isNotEmpty(cdProg)  ) {
				descricaoProg = cdProg;
			}
			
			mapa.put(idProg, descricaoProg);
		}
		
		return mapa;
	}
	

}