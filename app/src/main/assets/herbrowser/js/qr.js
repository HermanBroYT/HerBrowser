(() => {
 const start=document.getElementById('start'), stop=document.getElementById('stop'), video=document.getElementById('camera'), result=document.getElementById('result'), copy=document.getElementById('copy');
 let stream=null, active=false, detector=null, raf=0;
 async function scan(){ if(!active||!detector)return; try{ if(video.readyState>=2){const codes=await detector.detect(video); if(codes.length){result.textContent=codes[0].rawValue; stopCamera(); return;}}}catch(e){} raf=requestAnimationFrame(scan); }
 async function startCamera(){ try{ if(!('BarcodeDetector' in window)){result.textContent='Этот WebView не поддерживает встроенное распознавание QR-кодов. Используйте встроенный сканер HerBrowser или обновите WebView.';return;} detector=new BarcodeDetector({formats:['qr_code']}); stream=await navigator.mediaDevices.getUserMedia({video:{facingMode:{ideal:'environment'}},audio:false}); video.srcObject=stream; await video.play(); active=true; scan(); }catch(e){result.textContent='Не удалось открыть камеру. Проверьте разрешение камеры в Android и повторите попытку.';} }
 function stopCamera(){active=false;cancelAnimationFrame(raf);if(stream){stream.getTracks().forEach(t=>t.stop());stream=null;}if(video)video.srcObject=null;}
 start?.addEventListener('click',startCamera);stop?.addEventListener('click',stopCamera);copy?.addEventListener('click',async()=>{try{await navigator.clipboard.writeText(result.textContent);copy.textContent='Скопировано';setTimeout(()=>copy.textContent='Копировать результат',1200);}catch(e){result.focus?.();}});
 window.addEventListener('pagehide',stopCamera);
})();
