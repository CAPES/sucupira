package br.gov.capes.sucupira.coletaonline.jsf;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PessoaCategoriaPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;

/**
 * Classe de ajuda para entidades que extendem de PessoaCategoriaPrograma
 * 
 * @author Jusabe Samuel
 *
 */
public class PessoaCategoriaProgramaHelper {

	/**
	 * Preenche os dados na PessoaCategoriaPrograma a partir dos IDs passados
	 * @param obj
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public static <T extends PessoaCategoriaPrograma> void fillPessoaCategoriaPrograma(T obj) throws DAOException, ConfiguracaoAmbienteException {
		
		if(ValidatorUtil.isNotEmpty(obj.getCategoria()) && obj.getIdPessoaCategoriaProgramaSelecionada() > 0){
			if(obj.getCategoria().isDocente()){
				
				Docente doc = BeanUtil.getBean(GenericDao.class).findByPrimaryKey(Docente.class, obj.getIdPessoaCategoriaProgramaSelecionada());
				if(doc != null && doc.getPrograma().getId() == obj.getPrograma().getId()){
					doc.setVinculoAtual(BeanUtil.getBean(VinculoEmpregoDao.class).findByRelPessoaPrograma(doc.getRelacionamentoPessoa().getId(), doc.getPrograma().getId()));
					obj.setRelacionamento(doc.getRelacionamentoPessoa());
					obj.setDocente(doc);
				}
				
				obj.setDiscente(null);
				obj.setPartExterno(null);
				obj.setPosDoc(null);
                obj.setEgresso(null);
				
			}else if(obj.getCategoria().isDiscente()){
				
				Discente dis = BeanUtil.getBean(GenericDao.class).findByPrimaryKey(Discente.class, obj.getIdPessoaCategoriaProgramaSelecionada());
				if(dis != null && dis.getPrograma().getId() == obj.getPrograma().getId()){
					obj.setRelacionamento(dis.getRelacionamentoPessoa());
					obj.setDiscente(dis);
				}
				
				obj.setDocente(null);
				obj.setPartExterno(null);
				obj.setPosDoc(null);
                obj.setEgresso(null);
				
			}else if(obj.getCategoria().isParticipanteExterno()){

				ParticipanteProgramaIes ppies = BeanUtil.getBean(GenericDao.class).findByPrimaryKey(ParticipanteProgramaIes.class, obj.getIdPessoaCategoriaProgramaSelecionada());
				if(ppies != null && ppies.getPrograma().getId() == obj.getPrograma().getId()){
					obj.setRelacionamento(ppies.getRelacionamentoPessoa());
					obj.setPartExterno(ppies);
				}
				
				obj.setDocente(null);
				obj.setDiscente(null);
				obj.setPosDoc(null);
                obj.setEgresso(null);
				
			} else if (obj.getCategoria().isPosDoc()) {
				PosDoc posDoc = BeanUtil.getBean(GenericDao.class).findByPrimaryKey(PosDoc.class, obj.getIdPessoaCategoriaProgramaSelecionada());

				if (ValidatorUtil.isNotEmpty(posDoc) && posDoc.getPrograma().getId() == obj.getPrograma().getId()) {
					obj.setRelacionamento(posDoc.getRelacionamentoPessoa());
					obj.setPosDoc(posDoc);
				}

				obj.setDocente(null);
				obj.setDiscente(null);
				obj.setPartExterno(null);
                obj.setEgresso(null);
			} else if (obj.getCategoria().isEgresso()) {
                Egresso egresso = BeanUtil.getBean(GenericDao.class).findByPrimaryKey(Egresso.class, obj.getIdPessoaCategoriaProgramaSelecionada());

                if (ValidatorUtil.isNotEmpty(egresso) && egresso.getPrograma().getId() == obj.getPrograma().getId()) {
                    obj.setRelacionamento(egresso.getRelacionamentoPessoa());
                    obj.setEgresso(egresso);
                }

                obj.setDocente(null);
                obj.setDiscente(null);
                obj.setPartExterno(null);
                obj.setPosDoc(null);
            }
		} else {
			obj.setDocente(null);
			obj.setDiscente(null);
			obj.setPartExterno(null);
			obj.setPosDoc(null);
            obj.setEgresso(null);
		}
	}
	
}
