

export function createVoiceTransport(
 stream, onState, onCandidate
) {
 const pc = new RTCPeerConnection({
  iceServers: [{
   urls: "stun:stun.l.google.com:19302"
  }]
 });

 const audio = document.createElement("audio");
 audio.autoplay = true;
 audio.playsInline = true;
 document.body.appendChild(audio);

 stream.getTracks().forEach(track => {
  pc.addTrack(track, stream);
 });

 pc.ontrack = event => {
  audio.srcObject = event.streams[0]
   || new MediaStream([event.track]);

  audio.play().catch(() => {
   onState("audio-blocked");
  });
 };

 pc.onicecandidate = event => {
  if (event.candidate) {
   onCandidate(event.candidate.toJSON());
  }
 };

 pc.onconnectionstatechange = () => {
  onState(pc.connectionState);
 };

 return {
  pc,
  close() {
   pc.close();
   audio.srcObject = null;
   audio.remove();
  }
 };
}

// TONALITÉS DESTINYA VOICE

export function createVoiceTones() {
 let ctx;
 let timer;
 const nodes = new Set();

 function stop() {
  clearInterval(timer);
  timer = null;

  for (const node of nodes) {
   try {
    node.stop();
   } catch {}
  }

  nodes.clear();
 }

 function beep(freq, duration, delay = 0) {
  if (!ctx || ctx.state !== "running") return;

  const oscillator = ctx.createOscillator();
  const gain = ctx.createGain();
  const time = ctx.currentTime + delay;

  oscillator.type = "sine";
  oscillator.frequency.value = freq;

  gain.gain.setValueAtTime(0, time);
  gain.gain.linearRampToValueAtTime(
   0.055, time + 0.025
  );

  gain.gain.setValueAtTime(
   0.055, time + duration - 0.025
  );

  gain.gain.linearRampToValueAtTime(
   0, time + duration
  );

  oscillator.connect(gain);
  gain.connect(ctx.destination);

  nodes.add(oscillator);

  oscillator.onended = () => {
   nodes.delete(oscillator);
   oscillator.disconnect();
   gain.disconnect();
  };

  oscillator.start(time);
  oscillator.stop(time + duration);
 }

 return {
  async unlock() {
   const AudioContextClass =
    window.AudioContext ||
    window.webkitAudioContext;

   if (!AudioContextClass) return;

   ctx ||= new AudioContextClass();
   await ctx.resume();
  },

  play(type) {
   stop();

   if (type === "search" || type === "ring") {
    const pulse = () => {
     beep(440, 0.35);
     beep(480, 0.35, 0.5);
    };

    pulse();

    timer = setInterval(
     pulse,
     type === "search" ? 4000 : 2000
    );

   } else if (type === "connected") {
    beep(660, 0.15);
    beep(880, 0.2, 0.18);

   } else if (type === "end") {
    beep(440, 0.2);
    beep(330, 0.25, 0.25);

   } else if (type === "next") {
    beep(550, 0.12);
    beep(700, 0.12, 0.15);
   }
  },

  stop
 };
}
