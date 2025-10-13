 var mapa;    
function abrirMapa(coordenadas, contexto, readonly, callback) {
  if (!mapa) {
    //mapa = window.open('mapa.html','page','toolbar=no,location=no,status=no,menubar=no,scrollbars=no,resizable=no,width=800,height=600');      
  
    mapa = window.open(contexto+'/public/googlemaps/mapa.html','page','toolbar=no,location=no,status=no,menubar=no,scrollbars=no,resizable=no,width=800,height=600');      
      
    mapa.onbeforeunload = function(){
      mapa = null;
    }
    
    mapa.onload = function(){
      var map = mapa.map;

      mapa.posicionar(coordenadas, readonly);
      if(!readonly){
    	  
	       // cria botao de coordenada
	      var obterCoordenadaControlDiv = document.createElement('div');
	      var obterCoordenadaControl = new ObterCoordenadaControl(obterCoordenadaControlDiv, map,callback);
	      map.controls[11].push(obterCoordenadaControlDiv);
	
	
	      var caixaBuscaControlDiv = document.createElement('div');
	      var caixaBuscaControl = new CaixaBuscaControl(caixaBuscaControlDiv,map,coordenadas.busca);
	      map.controls[2].push(caixaBuscaControlDiv);
	      
      }
      
      window.coordenadas = coordenadas;
      //caso tenha informado um termno de busca efetua a busca
      if (coordenadas.busca!="" && isNaN(coordenadas.lat)   && isNaN(coordenadas.lng) ) {
        // place services
        // efetua a busca do item
        var service = mapa.PlacesService(map);
        service.textSearch({query: coordenadas.busca}, function(results,status){
          if (status=='OK'){
            var place = results[0];
            if (place.geometry.viewport) {
               map.fitBounds(place.geometry.viewport);
            } else {  
              map.setCenter(place.geometry.location);
              map.setZoom(17);
            }        
          }
        });
      }

     
    }
  } else {
    mapa.posicionar(coordenadas, readonly);
    
  }
}
    
function removerListernerMapa(map){
	google.maps.event.clearListeners(map);
	  
}

// função que cria a caixa de busca
function CaixaBuscaControl(controlDiv,map, busca){

  var input = document.createElement('input');
  input.placeholder="Informe um termo para busca";
  input.style.backgroundColor = '#fff';
  input.style.border = '2px solid #fff';
  input.style.borderRadius = '3px';
  input.style.boxShadow = '0 2px 6px rgba(0,0,0,.3)';
  input.style.marginBottom = '22px';
  input.style.marginTop= '15px';
  input.style.padding = '10px';
  input.style.width = '300px';

  var autocomplete = mapa.autocomplete(input);
  autocomplete.bindTo('bounds', map);

  controlDiv.appendChild(input);
  
  jQuery(input).val(busca);

  mapa.addListener(autocomplete, 'place_changed', function() {
    var place = autocomplete.getPlace();
    configurarLocalidade(map,place);
  });

}


// função usada para configurar a localidade dado um local
function configurarLocalidade(map,place){
  if (!place.geometry) {
    return;
  }

  if (place.geometry.viewport) {
    map.fitBounds(place.geometry.viewport);
  } else {  
    map.setCenter(place.geometry.location);
    map.setZoom(17);
  }
} 



function ObterCoordenadaControl(controlDiv, map,callback) {

  // Set CSS for the control border.
  var controlUI = document.createElement('div');
  controlUI.style.backgroundColor = '#fff';
  controlUI.style.border = '2px solid #fff';
  controlUI.style.borderRadius = '3px';
  controlUI.style.boxShadow = '0 2px 6px rgba(0,0,0,.3)';
  controlUI.style.cursor = 'pointer';
  controlUI.style.marginBottom = '22px';
  controlUI.style.textAlign = 'center';
  controlUI.title = 'clique para obter a coordenada';
  controlDiv.appendChild(controlUI);

  // Set CSS for the control interior.
  var controlText = document.createElement('div');
  controlText.style.color = 'rgb(25,25,25)';
  controlText.style.fontFamily = 'Roboto,Arial,sans-serif';
  controlText.style.fontSize = '18px';
  controlText.style.lineHeight = '38px';
  controlText.style.paddingLeft = '5px';
  controlText.style.paddingRight = '5px';
  controlText.style.fontWeight = 'bold';
  controlText.innerHTML = 'Obter coordenadas';
  controlUI.appendChild(controlText);

  //configura o click no controle
  controlUI.addEventListener('click', function() {
    callback(mapa.coordenadas);
    mapa.close();
    mapa = null;
  });
}
