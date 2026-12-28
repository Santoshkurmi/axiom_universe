// Region and world order also determine the matching illustration and map positions.
export const regions = [
  ['Departure', 'Aim, guide, dispatch', 'departure'],
  ['Matter', 'Bend, build, fold', 'matter'],
  ['Pulse', 'Fly, conduct, compete', 'pulse'],
  ['Memory', 'Investigate, rewind, inherit', 'memory'],
]
export const worlds = [
  {
    code:'OS', name:'Orbital Salvage', action:'Catch a drifting capsule', color:'#ffb479',
    premise:'A rescue pod is circling a broken station. Aiming where it is now will miss. Send a catcher to where it will be.',
    touch:'Tap one of two rails, then tap a launch beat. The green dot previews where the capsule will be when the catcher arrives.',
    scene:'Ivory rings, rust-red moons, short bursts of gold propulsion. A recovered pod becomes a lit window in the station.',
    teaching:'A numbered strip pairs each tick with a position. A missed catch leaves both arrival dots visible.',
    risk:'Cut continuous physics if small drag differences change a correct plan. Use integer sectors for the first game.',
    stars:[42,18], hero:1
  },
  {
    code:'GD', name:'Glassback Delta', action:'Guide a herd with shade', color:'#80e3be',
    premise:'The glassbacks follow shade. Their shells can form a stepping path, but the last animal may need the very patch you are about to move.',
    touch:'Drag a fabric canopy over two banks or pick its starting post. Watch the herd gather before sending a walker.',
    scene:'Turquoise pools, huge peach blossoms, dappled leaves and glass shells with crisp ivory rims. A safe crossing fills the gardens with visitors.',
    teaching:'A tiny sun icon marks exposed ground. Each creature has a visible preference and a tappable reason for moving.',
    risk:'If the herd appears random, reduce the number of preferences. Never hide tie order.',
    stars:[53,61], hero:1
  },
  {
    code:'NF', name:'Night Freight', action:'Get both trains home', color:'#ffd480',
    premise:'Two trains share one stretch of track. Sometimes the kindest thing you can do is leave it empty for a minute.',
    touch:'Place a departure ticket into a timetable. Pull the lever to see both journeys together.',
    scene:'Ink-blue peaks, warm carriage windows, enamel departure boards and copper rails. A successful line lights a new station on the map.',
    teaching:'A striped overlap means two trains want the same track. A small clock shows exactly how late an arrival would be.',
    risk:'If testers spend more time reading than planning, return to a five-beat strip and two tickets.',
    stars:[86,27], hero:1
  },
  {
    code:'PV', name:'Prism Vault', action:'Bend a beam around a corner', color:'#73dceb',
    premise:'A dark glass palace wakes one room at a time. Reflections, shadows and viewpoints can reach places your hands cannot.',
    touch:'Turn a mirror in quarter steps until a beam reaches a hidden lantern. Undo a turn to compare the paths.',
    scene:'Sea-green glass, bright spectral caustics and deep obsidian floors. Each recovered lantern projects a new doorway.',
    teaching:'Label each channel with a distinct line pattern. Replace bright flashes with still beam segments.',
    risk:'A solution must remain readable in grayscale. Trace a finite number of rays and flag cycles.',
    stars:[41,18], hero:1
  },
  {
    code:'CP', name:'Clockwork Peaks', action:'Bring a mountain clock to life', color:'#ffc078',
    premise:'A town runs on the movement of one clock. A tiny change in a toothed wheel can keep the entire valley on time.',
    touch:'Snap a cog between two axles. Wind one turn and compare the hands with the noon marks.',
    scene:'Exposed brass, dark slate, vermilion cable cars and pine silhouettes. Working machinery moves in the distant town.',
    teaching:'Show rotation arrows and one visible tooth contact at a time. Offer numerical labels on request.',
    risk:'Use discrete sockets and invented load units. Real construction guidance is outside the game.',
    stars:[54,58], hero:1
  },
  {
    code:'PI', name:'Paperfold Isles', action:'Fold a mountain to a star', color:'#ff9e95',
    premise:'The world is one sheet of paper. Fold it to join places, hide hazards and make a path that cannot exist on the flat map.',
    touch:'Choose a dashed crease and a side. Preview the flipped flap before pressing it down.',
    scene:'Chalk paper, cut vermilion edges and tiny printed pines. Long shadows describe which layer is on top.',
    teaching:'Show the backside pattern, visible overlap and a step-back view after each fold.',
    risk:'A decorative perspective must never decide which faces touch. Start with one sheet on a square lattice.',
    stars:[85,25], hero:1
  },
  {
    code:'SC', name:'Sky Circuit', action:'Bank through cloud gates', color:'#83d6ff',
    premise:'Float above a city of clouds. Choose an inside line, trade altitude for speed or build the wings that make a difficult turn possible.',
    touch:'Drag a turning arc through two gates or set its radius with buttons. Release for a short glide.',
    scene:'Coral gliders, cyan contrails and bright cloud shelves. A route becomes a looping pennant above the course.',
    teaching:'A practice trace shows clearance, with pause-and-plan controls alongside any continuous challenge.',
    risk:'Treat timed and planned runs as separate formats. A slow phone cannot decide a multiplayer result.',
    stars:[39,18], hero:1
  },
  {
    code:'CG', name:'Chime Gardens', action:'Make two bells bloom together', color:'#d4b1ff',
    premise:'The garden opens when patterns meet. Slide pulses, conducting cues and silent spaces into a shared clock.',
    touch:'Move a pulse on a six-beat ring until the two visual patterns meet on the blossom.',
    scene:'Indigo flowers, brass bells, translucent violet ripples and little music boxes. A solved loop grows a new bloom.',
    teaching:'Every cue has a visible shape and a step button. Play is complete with the device muted.',
    risk:'Separate pattern reasoning from performance timing. No microphone or licensed soundtrack is required.',
    stars:[54,57], hero:1
  },
  {
    code:'EA', name:'Ember Arena', action:'Draw a border around hearths', color:'#ff9a73',
    premise:'A friendly rival reads your intentions. Give up a tempting claim, bluff or cooperate under rules that both players can see.',
    touch:'Place a frontier segment and preview which hearths a closed loop would claim. A visible rival takes a turn.',
    scene:'Basalt terraces, bright molten seams and two opposing banners. Banners also use different cuts and emblems.',
    teaching:'Start against a labeled local opponent with scripted examples. Show both decisions after reveal.',
    risk:'An opening that beats every response invalidates a competitive brief. Friendly exhibition comes first.',
    stars:[86,27], hero:1
  },
  {
    code:'CB', name:'City of Beliefs', action:'Show a witness what changed', color:'#8cd9ce',
    premise:'A street is open, but the courier still thinks it is closed. Arrange evidence that the courier can actually see.',
    touch:'Move a witness to a window. Compare the public map with the dated map in their notebook.',
    scene:'Turquoise shutters, apricot alley lights and illustrated testimony cards. A changed belief changes the route a character walks.',
    teaching:'Tap a character to read what they saw and when. Never infer real feelings or rely on facial expressions.',
    risk:'A mystery must be solvable from disclosed evidence. A wrong alternative needs a visible contradiction.',
    stars:[40,21], hero:1
  },
  {
    code:'AE', name:'Archive of Echoes', action:'Team up with your past self', color:'#a9bfff',
    premise:'One of your past decisions can become a helper. A loop can hold a switch for you or repeat a mistake at precisely the wrong moment.',
    touch:'Record three steps to a switch, rewind and take the other path as the echo repeats those steps.',
    scene:'A blue hourglass, purple vines and illuminated vellum. Solid footprints mark the present and dashed ones mark the past.',
    teaching:'Keep the original recording visible beside the playhead. Name what resets and what survives.',
    risk:'Cap active recordings and reject histories that need two incompatible values for the same object.',
    stars:[54,55], hero:1
  },
  {
    code:'CC', name:'Century Crossing', action:'Build for the next generation', color:'#f2d796',
    premise:'Plan a city in three eras. The bridge you build now may carry a railway or cut off a neighborhood decades later.',
    touch:'Place a foundation on one of three sites. Slide between now and the forecast before committing.',
    scene:'Weathered masonry on one bank, solar spires on the other. The same landmark changes material across three eras.',
    teaching:'Show a single inherited consequence at each handoff. Let players revisit the decision that created it.',
    risk:'Do not score morality. Measure a declared promise and show trade-offs to support alternative endings.',
    stars:[87,26], hero:1
  },
]
