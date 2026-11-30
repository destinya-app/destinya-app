export function createVisualTransport(
 stream,
 remoteVideo,
 onState,
 onCandidate
) {

 const pc = new RTCPeerConnection({

  iceServers: [
   {
    urls: "stun:stun.l.google.com:19302"
   },
   {
    urls: "stun:stun1.l.google.com:19302"
   }
  ]

 });

 const remoteStream = new MediaStream();

 remoteVideo.srcObject = remoteStream;
 remoteVideo.autoplay = true;
 remoteVideo.playsInline = true;

 stream.getTracks().forEach(track => {

  pc.addTrack(track, stream);

 });

 pc.ontrack = event => {

  if (!remoteStream.getTracks().some(
   track => track.id === event.track.id
  )) {
   remoteStream.addTrack(event.track);
  }

  remoteVideo.play().catch(console.error);

 };

 pc.onicecandidate = event => {

  if (event.candidate) {

   onCandidate(event.candidate.toJSON());

  }

 };

 pc.onconnectionstatechange = () => {

  onState(pc.connectionState);

 };

 async function replaceCamera(track) {

  const sender = pc.getSenders().find(
   item => item.track?.kind === "video"
  );

  if (sender) {

   await sender.replaceTrack(track);

  }

 }

 function close() {

  pc.ontrack = null;
  pc.onicecandidate = null;
  pc.onconnectionstatechange = null;

  pc.close();

  remoteVideo.srcObject = null;

 }

 return {
  pc,
  replaceCamera,
  close
 };

}
