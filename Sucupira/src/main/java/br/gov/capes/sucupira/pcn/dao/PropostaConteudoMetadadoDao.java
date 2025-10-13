package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Responsável realizar as consultas que diz respeito aos metadados vinculados às propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaConteudoMetadadoDao extends GenericDao{
	
	/**
	 * Recupera os conteúdos metadados vinculados à proposta
	 * 
	 * @param idProposta
	 * @param idMetadado
	 * @return
	 */
	public List<PropostaConteudoMetadado> findByPropostaMetadado(long idProposta, long idMetadado){
		try {
			String hql = 	" SELECT conteudo.id, conteudo.proposta.id, conteudo.conteudo, " + 
							" conteudo.dhInicio, conteudo.dhFim, " + 
							
							" detalhe.id, detalhe.nmDetalheMetadadoPrograma, " + 
							" detalhe.nrOrdemApresentacao, detalhe.textoAjuda, detalhe.qtCaracteres, " + 
							" detalhe.inHabilitaConteudo, detalhe.descricao, detalhe.dhInicio, detalhe.dhFim, detalhe.tipoDado, " + 
							
							" metadado.id, metadado.nmItemPropostaPrograma, " + 
							" metadado.textoAjuda, metadado.nrOrdemApresentacao, " + 
							" metadado.dhInicio, metadado.dhFim, " + 
							
							" formulario.id, evento.id, evento.denominacao, " + 
							" conteudos.id, conteudos.vlConteudoMetadado, conteudos.dhInicio, conteudos.dhFim " + 
							
							" FROM PropostaConteudoMetadado conteudo " + 
							" JOIN conteudo.detalhe detalhe " + 
							" JOIN detalhe.metadadoPrograma metadado " + 
							" JOIN metadado.formulario formulario " +
							" JOIN formulario.evento evento " + 
							" LEFT JOIN detalhe.conteudosMetadado conteudos " + 
							
							" WHERE conteudo.proposta.id = :idProposta " + 
							" AND metadado.id = :idMetadado " +
							" AND evento.id = :idEvento " + 
							" ORDER BY conteudo.detalhe.nrOrdemApresentacao";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idProposta", idProposta);
			q.setParameter("idMetadado", idMetadado);
			q.setParameter("idEvento", Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO);
			
			@SuppressWarnings("unchecked")
			List<Object[]> result = q.getResultList();
		
			List<PropostaConteudoMetadado> propConteudoMetadado = new ArrayList<PropostaConteudoMetadado>();
			
			for(Object[] obj: result){
				int i = 0;
				PropostaConteudoMetadado conteudo = new PropostaConteudoMetadado();
				conteudo.setId((Long)obj[i++]);
				conteudo.setProposta(new PropostaPrograma());
				conteudo.getProposta().setId((Long)obj[i++]);
				conteudo.setConteudo((String)obj[i++]);
				conteudo.setDhInicio((Date)obj[i++]);
				conteudo.setDhFim((Date)obj[i++]);
				
				DetalheMetadadoPrograma detalhe = new DetalheMetadadoPrograma();
				detalhe.setId((Long)obj[i++]);
				detalhe.setNmDetalheMetadadoPrograma((String)obj[i++]);
				detalhe.setNrOrdemApresentacao((Long)obj[i++]);
				detalhe.setTextoAjuda((String)obj[i++]);
				detalhe.setQtCaracteres((Long)obj[i++]);
				detalhe.setInHabilitaConteudo((Boolean)obj[i++]);
				detalhe.setDescricao((String)obj[i++]);
				detalhe.setDhInicio((Date)obj[i++]);
				detalhe.setDhFim((Date)obj[i++]);
				detalhe.setTipoDado((String)obj[i++]);

				MetadadosPrograma metadado = new MetadadosPrograma();
				metadado.setId((Long)obj[i++]);
				metadado.setNmItemPropostaPrograma((String)obj[i++]);
				metadado.setTextoAjuda((String)obj[i++]);
				metadado.setNrOrdemApresentacao((Long)obj[i++]);
				metadado.setDhInicio((Date)obj[i++]);
				metadado.setDhFim((Date)obj[i++]);
				
				metadado.setFormulario(new FormularioMetadadoPrograma());
				metadado.getFormulario().setId((Long)obj[i++]);
				metadado.getFormulario().setEvento(new Evento());
				metadado.getFormulario().getEvento().setId((Long)obj[i++]);
				metadado.getFormulario().getEvento().setDenominacao((String)obj[i++]);
				
				detalhe.setMetadadoPrograma(metadado);
				
				conteudo.setDetalhe(detalhe);

				if(propConteudoMetadado.contains(conteudo))
					conteudo = propConteudoMetadado.get(propConteudoMetadado.indexOf(conteudo));
				else
					propConteudoMetadado.add(conteudo);
				
				if(ValidatorUtil.isEmpty(detalhe.getConteudosMetadado())){
					detalhe.setConteudosMetadado(new ArrayList<ConteudoMetadado>());
				}
				
				Object idConteudo = obj[i++]; 
				if(idConteudo != null){
					ConteudoMetadado cm = new ConteudoMetadado();
					cm.setId((Long)idConteudo);
					cm.setVlConteudoMetadado((String)obj[i++]);
					cm.setDhInicio((Date)obj[i++]);
					cm.setDhFim((Date)obj[i++]);
					
					if(!detalhe.getConteudosMetadado().contains(cm))
						detalhe.getConteudosMetadado().add(cm); 
				}
			}
			return propConteudoMetadado;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

}
