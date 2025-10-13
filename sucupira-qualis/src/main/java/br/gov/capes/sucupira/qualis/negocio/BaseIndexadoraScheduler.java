package br.gov.capes.sucupira.qualis.negocio;

import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por verificar de tempos em tempos a existência de bases indexadoras.
 *
 * @author Thalisson Muriel
 *
 */
@Singleton
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class BaseIndexadoraScheduler extends ProcessadorSucupira{

	@EJB
	private ProcessadorBaseIndexadora processador;
		
	@Inject
    private BoundSessionContext sessionContext;
	
	public void verificaBasesIndexadoras() throws Exception{
//		sessionContext.associate(new HashMap<String, Object>());
//		sessionContext.activate();
//		
//		try {
//			List<VeiculoPublicacaoAdapter> veiculos = getDao(VeiculoPublicacaoQualisDao.class).findByTituloCodigo("%%%");
//			List<BaseIndexadora> basesBanco = getGenericDao().findAll(BaseIndexadora.class);
//			
//			List<BaseIndexadora> basesCadastrar = new ArrayList<BaseIndexadora>();
//			List<BaseIndexadora> basesAtualizar = new ArrayList<BaseIndexadora>();
//			
//			Map<BaseIndexadora, List<VeiculoPublicacao>> mapaBasesVeiculos = new HashMap<BaseIndexadora, List<VeiculoPublicacao>>();
//			
//			for(int i=0; i<veiculos.size();){
//				VeiculoPublicacao v = (VeiculoPublicacao) veiculos.get(i);
//				v.setMapaBasesValor(new HashMap<String, String>());
//				
//				System.out.println(i+1);
//				
//				try {
//					List<BaseIndexadora> basesServico = PeriodicosHelper.getBasesIndexadoras(v.getIdentificador().getCodigo());
//					
//					System.out.println(i+1 + " -> " + v.getIdentificador().getCodigo() + " : possui " + basesServico.size() + " bases");
//					
//					for(BaseIndexadora b : basesServico){
//						System.out.println("Base: " + b.getNome() + " - " + b.getNome());
//						
//						if(basesBanco.contains(b)){
//							BaseIndexadora baseBanco = basesBanco.get(basesBanco.indexOf(b));
//							
//							if(!baseBanco.getValor().equals(b.getValor()) && !basesAtualizar.contains(b)){
//								baseBanco.setValor(b.getValor());
//								basesAtualizar.add(baseBanco);
//							}
//							
//							if(!mapaBasesVeiculos.containsKey(baseBanco))
//								mapaBasesVeiculos.put(baseBanco, new ArrayList<VeiculoPublicacao>());
//							
//							
//							if(mapaBasesVeiculos.get(baseBanco).contains(v))
//								mapaBasesVeiculos.get(baseBanco).get(mapaBasesVeiculos.get(baseBanco).indexOf(v)).getMapaBasesValor().put(b.getNome(), b.getValor());
//							else{
//								v.getMapaBasesValor().put(b.getNome(), b.getValor());
//								mapaBasesVeiculos.get(baseBanco).add(v);
//							}
//							
//						} else {
//							if(!basesCadastrar.contains(b))
//								basesCadastrar.add(b);
//							
//							if(!mapaBasesVeiculos.containsKey(b))
//								mapaBasesVeiculos.put(b, new ArrayList<VeiculoPublicacao>());
//							
//							if(mapaBasesVeiculos.get(b).contains(v))
//								mapaBasesVeiculos.get(b).get(mapaBasesVeiculos.get(b).indexOf(v)).getMapaBasesValor().put(b.getNome(), b.getValor());
//							else{
//								v.getMapaBasesValor().put(b.getNome(), b.getValor());
//								mapaBasesVeiculos.get(b).add(v);
//							}
//						}
//					}
//					
//					i++;
//				} catch (ConnectException e) {
//					if(i>0)
//						i--;
//				} catch (UnmarshalException e) {
//					i++;
//				}
//				
//			}
//			
//			processador.cadastrarBases(basesCadastrar);
//			
//			processador.atualizarBases(basesAtualizar);
//			
//			processador.atualizaBasesVeiculos(mapaBasesVeiculos);
//		} catch (Exception e) {	
//			e.printStackTrace();
//			throw new Exception(e);
//		} finally {
//            sessionContext.invalidate();
//            sessionContext.deactivate();
//        }
	}
	
}