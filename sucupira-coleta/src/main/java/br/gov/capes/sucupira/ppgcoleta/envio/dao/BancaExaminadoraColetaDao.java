package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Dao responsável por operar consultas sobre a BancaExaminadora
 * @author Jusabe Samuel
 *
 */
public class BancaExaminadoraColetaDao extends GenericDao{

	/**
	 * Busca a banca examinadora do trabalho de conclusão
	 * @param idsTrabalhoConclusao
	 * @param idPrograma
	 * @return
	 */
	public Map<TrabalhoConclusao, HashSet<BancaExaminadora>> findGeral(Collection<Long> idsTrabalhoConclusao, long idPrograma){
		
		String sql = 	" SELECT DISTINCT banca.id_banca_examinadora, banca.id_trabalho_conclusao, " +
						" banca.id_rel_membro, relPessoa.id_tipo_relacionamento, " +
						" papelPessoa.id_tipo_papel, pessoa.nm_pessoa, " +
						" banca.id_docente, banca.ID_PARTICIPANTE_PPG_IES, banca.ID_POS_DOC, " +
						" banca.id_discente, banca.id_egresso, egresso.an_egresso, discente.id_programa as id_prog_discente, prod_trabalho_egresso.dt_producao " +
						
						" FROM ppg_online.banca_examinadora banca " +
						" JOIN corporativo.relacionamento_pessoa relPessoa ON banca.id_rel_membro = relPessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						
						" LEFT JOIN ppg_online.discente discente ON discente.id_discente = banca.id_discente " +
                        " LEFT JOIN ppg_online.egresso egresso ON egresso.id_egresso = banca.id_egresso " +
                        " LEFT JOIN ppg_online.producao prod_trabalho_egresso on prod_trabalho_egresso.id_producao_intelectual = egresso.id_trabalho_conclusao " +

						
						" WHERE banca.id_programa = :idPrograma " +
						" AND " + SQLUtil.gerarStringIn("banca.id_trabalho_conclusao", idsTrabalhoConclusao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		Map<TrabalhoConclusao, HashSet<BancaExaminadora>> mapa = new HashMap<TrabalhoConclusao, HashSet<BancaExaminadora>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			BancaExaminadora banca = new BancaExaminadora();
			banca.init();
			
			banca.setId(parseLong(obj[i++]));
			banca.getTrabalhoConclusao().setId(parseLong(obj[i++]));
			banca.getRelacionamentoPessoa().setId(parseLong(obj[i++]));
			banca.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(parseLong(obj[i++])));
			banca.getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[i++])));
			banca.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			banca.setDocente(new Docente(parseLong(obj[i++])));
			banca.setPartExterno(new ParticipanteProgramaIes(parseLong(obj[i++])));
			banca.setPosDoc(new PosDoc(parseLong(obj[i++])));
			banca.setDiscente(new Discente(parseLong(obj[i++])));
            banca.setEgresso(new Egresso(parseLong(obj[i++])));
            banca.getEgresso().setAno(parseInteger(obj[i++]));

			banca.getDiscente().setPrograma(new Programa(parseLong(obj[i++])));


			if( ValidatorUtil.isNotEmpty(banca.getEgresso()) ) {
			    banca.getEgresso().setDataTitulacao(parseDate(obj[i++]));
            }

			
			if(!mapa.containsKey(banca.getTrabalhoConclusao())){
				mapa.put(banca.getTrabalhoConclusao(), new HashSet<BancaExaminadora>());
			}
			
			mapa.get(banca.getTrabalhoConclusao()).add(banca);
		}
		
		return mapa;
	}
}
