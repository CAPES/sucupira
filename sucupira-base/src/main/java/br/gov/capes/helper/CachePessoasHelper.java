package br.gov.capes.helper;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.Pessoa;

@Named
@SessionScoped
public class CachePessoasHelper implements Serializable {

    public static final int CACHE_DISCENTES_PROGRAMA = 1;

    private static ConcurrentHashMap<Long,CopyOnWriteArrayList<Pessoa>> mapaDiscentePrograma = new ConcurrentHashMap<Long,CopyOnWriteArrayList<Pessoa>>();

    private static <T> T getBean(Class<T> type){
        return BeanUtil.getBean(type);
    }



    public static void preencherPessoasPrograma(Long idProgramaCoordenacao, int cache) {
        if(cache == CACHE_DISCENTES_PROGRAMA) {
            if(ValidatorUtil.isEmpty(mapaDiscentePrograma.get(idProgramaCoordenacao))) {
                CopyOnWriteArrayList<Pessoa> pessoas = ((PessoaDao)getBean(PessoaDao.class)).findIdPessoasDiscenteByPrograma(idProgramaCoordenacao);
                mapaDiscentePrograma.put(idProgramaCoordenacao,pessoas);

            }
        }

    }

    public static List<Long> getPessoasSemelhantes(String nome, long idPrograma,  int cache) {
        List<Long> pessoasSemelhantes = new ArrayList<Long>();
        CopyOnWriteArrayList<Pessoa> cacheBusca = new CopyOnWriteArrayList<Pessoa>();
        if(cache == CACHE_DISCENTES_PROGRAMA) {
            cacheBusca = mapaDiscentePrograma.get(idPrograma);
        }

        if(ValidatorUtil.isNotEmpty(cacheBusca) && ValidatorUtil.isNotEmpty(nome) && ValidatorUtil.isNotEmpty(nome.trim()) && nome.trim().length() >= 3) {
            String nomeConsulta = StringUtil.toAscii(nome.trim().toUpperCase());
            for(Pessoa p : cacheBusca) {
                if(StringUtil.toAscii(p.getNmPessoa().trim().toUpperCase()).contains(nomeConsulta)) {
                    pessoasSemelhantes.add(p.getId());
                }
            }
        }

        return pessoasSemelhantes;
    }

    public static void addPessoaCache(Pessoa pessoa, long idPrograma, int cache) {

        if(cache == CACHE_DISCENTES_PROGRAMA) {
            //É necessário um prévio carregamento para poder usar. Isto evita utilização de listas com nomes insuficientes.
            if (mapaDiscentePrograma != null && ValidatorUtil.isNotEmpty(mapaDiscentePrograma.get(idPrograma)) && pessoa != null && ValidatorUtil.isNotEmpty(pessoa.getNmPessoa()) && pessoa.getId() > 0) {

                CopyOnWriteArrayList<Pessoa> pessoas = mapaDiscentePrograma.get(idPrograma);

                if (ValidatorUtil.isNotEmpty(pessoas)) {

                    boolean contemPessoa = false;

                    for (Pessoa p : pessoas) {
                        if (p.getId() == pessoa.getId()) {
                            contemPessoa = true;
                        }
                    }
                    if (!contemPessoa) {
                        pessoas.add(pessoa);
                    }
                }
            }
        }
    }


}
