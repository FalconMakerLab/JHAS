export function bannerFilename(caption: string, iso: string): string {
  const name = caption.toLowerCase().replace(/ł/g, 'l').normalize('NFD')
    .replace(/\p{M}/gu, '').replace(/[^a-z0-9]+/g, '-').slice(0, 80).replace(/^-|-$/g, '');
  const stamp = new Intl.DateTimeFormat('sv-SE', {
    timeZone: 'Europe/Warsaw', year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  }).format(new Date(iso)).replace(' ', '_').replace(/:/g, '-');
  return `${name || 'pomiar'}_${stamp}.png`;
}

export async function renderPng(svg: SVGSVGElement): Promise<string> {
  const image = new Image();
  const source = new XMLSerializer().serializeToString(svg);
  image.src = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(source);
  await image.decode();

  const canvas = document.createElement('canvas');
  canvas.width = svg.viewBox.baseVal.width;
  canvas.height = svg.viewBox.baseVal.height;
  const context = canvas.getContext('2d');
  if (!context) throw new Error('Canvas unavailable');
  context.drawImage(image, 0, 0, canvas.width, canvas.height);
  return canvas.toDataURL('image/png');
}
