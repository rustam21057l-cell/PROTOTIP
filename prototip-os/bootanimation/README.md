# PROTOTIP OS boot animation concept

The adjacent `preview.html` is an animated browser concept for the boot identity: graphite background, a thin lime/cyan orbital ring, the PROTOTIP mark, then a short "Система запускается" status.

It is **not** an Android `bootanimation.zip`. Android boot animation uses numbered image frames plus `desc.txt`; the final frame sequence must be exported at the exact supported resolution and checked against the target boot animation service. No binary boot animation is shipped until display dimensions, frame rate and panel behavior are verified.

Design rules:
- short, calm animation; no strobing or rapid flashes;
- high contrast on dark background;
- keep the mark centered and safe from rounded display edges;
- no sound by default;
- do not modify boot partitions as part of this design task.
