const $ = id => document.getElementById(id)
const menu = $('menu')
function toggle(open) {
  $('nav').classList.toggle('open',open)
  menu.setAttribute('aria-expanded',String(open))
}
menu.onclick = () => toggle(menu.getAttribute('aria-expanded') !== 'true')
$('nav').onclick = () => toggle(false)
document.addEventListener('keydown',event => { if (event.key === 'Escape') toggle(false) })

// Small original item sprites for the example inventory.
const sprites = {
  'Pickaxe': '<path fill="#874d31" d="M1 13h2v-2h2V9h2V7h2V5h2v3H9v2H7v2H5v2H3v2H1z"/><path fill="#dba66c" d="M2 13h2v1H2zm2-2h2v1H4zm2-2h2v1H6z"/><path fill="#116569" d="M3 1h8v2h3v3h2v8h-3V9h-2V6H8V4H3z"/><path fill="#36d9d0" d="M3 1h7v1h2v2h2v2h1v7h-1V8h-2V6h-2V4H7V3H3z"/><path fill="#c0fff3" d="M3 1h6v1H3zm7 2h2v1h-2zm3 2h1v2h-1z"/>',
  'Sword':'<path fill="#92562d" d="M1 13h2v-2h2v-1h2v2H5v2H3v2H1z"/><path fill="#8295ab" d="M5 9h2V7h2V5h2V3h2V1h3v4h-2v2h-2v2h-2v2H8v2H6z"/><path fill="#f3f5fa" d="M5 9h2V7h2V5h2V3h2V1h3v2h-2v2h-2v2h-2v2H8v2H5z"/><path fill="#f3bc54" d="M2 7h2v2h2v2h2v2h2v2H7v-2H5v-2H3V9H2zm-2 7h2v2H0z"/>',
  'Chestplate':'<path fill="#70839e" d="M1 2h4v2h2v1h3V4h1V2h4v1h1v5h-3v7H3V8H0V3h1z"/><path fill="#c6d2e0" d="M1 2h4v3h2v1h3V5h2V2h3v5h-3v6H4V7H1z"/><path fill="#f3f6fc" d="M1 2h4v2H2v2H1zm11 0h3v2h-3zM5 7h5v1H6v2H5z"/>',
  'Boots':'<path fill="#126b68" d="M2 3h5v11H0V9h2zm7 0h5v6h2v5H9z"/><path fill="#49d6c4" d="M2 4h4v8H0V9h2zm7 0h4v6h2v2H9z"/><path fill="#acfff0" d="M2 4h2v5H2zm7 0h2v5H9zm-9 6h3v1H0zm12 0h3v1h-3z"/>',
  'Grass blocks':'<path fill="#9a603c" d="M1 2h14v13H1z"/><path fill="#713e2f" d="M1 8h4v2H1zm8 1h3v3H9zm-4 4h3v2H5zm8 0h2v2h-2z"/><path fill="#d19262" d="M6 8h2v2H6zm-4 3h2v2H2zm10-5h2v2h-2z"/><path fill="#579443" d="M1 2h14v4h-3v2h-2V6H6v2H4V6H1z"/><path fill="#92ca56" d="M1 2h14v2h-4v1H8V4H3v1H1z"/>',
  'Apples':'<path fill="#95613d" d="M7 1h2v5H7z"/><path fill="#7ec54e" d="M9 2h2V1h3v2h-2v1H9z"/><path fill="#ad2b38" d="M3 5h4v1h3V5h4v2h1v5h-2v2h-2v1H5v-1H3v-2H1V7h2z"/><path fill="#f34d47" d="M3 5h4v1h3V5h3v2h1v3h-2v2H7v1H4v-2H2V7h1z"/><path fill="#ffd6ae" d="M4 6h3v1H5v2H4z"/>',
  'Diamonds':'<path fill="#168893" d="M6 1h4v2h2v2h2v2h2v4h-2v2h-3v2H5v-2H2v-2H0V7h2V5h2V3h2z"/><path fill="#55e6da" d="M6 2h4v2h2v2h2v4h-2v2H4v-2H2V6h2V4h2z"/><path fill="#eaffff" d="M6 2h3v2H6v2H4v3H2V6h2V4h2zM6 8h4v2H6z"/>',
  'Torches':'<path fill="#8d5232" d="M6 6h4v10H6z"/><path fill="#d9985c" d="M6 7h2v7H6z"/><path fill="#fb8033" d="M5 2h2V0h2v2h2v5H5z"/><path fill="#ffde5b" d="M6 2h3v2h1v2H6z"/><path fill="#fff7af" d="M7 3h2v2H7z"/>'
}
const gear = Object.keys(sprites).slice(0,4).map(name => [name,1])
const cargo = [['Grass blocks',64],['Apples',12],['Diamonds',8],['Torches',32]]
function slots(id,items) {
  $(id).replaceChildren()
  for (let i=0;i<8;i++) {
    const slot = document.createElement('div')
    slot.className = 'slot'
    if (items[i]) {
      const [name,count] = items[i]
      slot.title = name + ' × ' + count
      slot.setAttribute('role','img')
      slot.setAttribute('aria-label',slot.title)
      slot.innerHTML = '<svg viewBox="0 0 16 16" aria-hidden="true">'+sprites[name]+'</svg>'+(count>1?'<i>'+count+'</i>':'')
    }
    $(id).append(slot)
  }
}
function preview() {
  const percent = Number($('share').value)
  const split = pct => cargo.map(([name,n])=>[name,n*pct/100]).filter(([,n])=>n)
  slots('kept',[...gear,...split(percent)])
  slots('dropped',split(100-percent))
  $('value').textContent = percent+'%'
  $('explain').textContent = 'You keep your gear and '+(116*percent/100)+' of 116 other items.'
}
$('share').oninput = preview
$('reset').onclick = () => { $('share').value=0; preview() }
preview()

// Status is specific to the feature tested, especially for grave mods.
const integrations = [
 ['slots','Curios API','curios','Tested','Equipped rings · Curios 9.5.1'],
 ['slots','Trinkets','trinkets','Adapter','Optional slot support. Verify in your pack.'],
 ['slots','Accessories','accessories','Adapter','Optional slot support. Verify in your pack.'],
 ['slots','The Aether','aether','Conditional','Standard inventory or supported slot APIs only.'],
 ['slots','Baubles','baubles','Limited','No direct support for legacy Baubles slots.'],
 ['graves bags soul','Corpse','corpse','Tested','Bag refill and Soulbound · 1.1.13. Ensorcellation · 1.0.23 on Forge 1.20.1.'],
 ['graves soul','Corail Tombstone','corail-tombstone','Tested','Soulbound only · 9.5.6'],
 ['graves soul','You’re in Grave Danger','yigd','Tested','Soulbound only · 2.0.13'],
 ['graves','GraveStone Mod','gravestone-mod','Untested','Check recovery in a test world.'],
 ['graves','Gravestones','gravestones','Untested','Check recovery in a test world.'],
 ['bags','Vanilla bundles','https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#keep-the-backpack-and-risk-the-contents','Tested','Split contents and refill from Corpse · NeoForge 1.21.1'],
 ['bags','Sophisticated Backpacks','sophisticated-backpacks','Tested','Main storage and Corpse refill · 3.25.28.1537'],
 ['bags','Traveler’s Backpack','travelersbackpack','Tested','Cargo split and Corpse refill in a regular inventory slot · 10.1.33'],
 ['bags','Useful Backpacks','useful-backpacks','Tested','Cargo split and Corpse refill · 3.0.2.129'],
 ['bags','Inmis','inmis','Adapter','Fabric 1.21.1 storage adapter. Verify recovery in your pack.'],
 ['bags','Beans Backpacks (Legacy)','beans-backpacks','Limited','Whole bags only · Forge 1.20.1. No cargo split or refill.'],
 ['bags','Sophisticated Core','sophisticated-core','Library','Used by Sophisticated Backpacks · 1.4.5.1499'],
 ['bags','U Team Core','u-team-core','Library','Used by Useful Backpacks · 5.6.2.384'],
 ['soul','Ensorcellation','ensorcellation','Tested','Level loss, permanence and Corpse · Forge 1.20.1. Also reviewed the 1.19.2 handler.'],
 ['soul','CoFH Core','cofh-core','Reviewed','Supplies Soulbound and rolls for level loss in 1.12.2 packs.'],
 ['soul','Thermal Foundation','thermal-foundation','Conditional','Forge 1.12.2 packs use CoFH Core’s Soulbound enchantment.'],
 ['soul','Ender IO','enderio','Reviewed','Legacy enchantment matching · Forge 1.7.10 and 1.12.2'],
 ['soul','SF’s SoulBound','sfs-soulbound','Tested','One enchanted tool returned without extra wear · 1.0.0'],
 ['soul','Soul Bound Enchantment · iMoonDay','soulbound-enchantment','Tested','Soulbound Enchantment on Modrinth · 1.0.1. Tested with and without Corpse.'],
 ['soul','Soulbound · Up','soulbound','Reviewed','Fabric 1.20.1 · soulbound:soulbound. The mod controls return and level loss.'],
 ['soul','Soulbound Enchantment · awildhooman','awildhooman-soulbound-enchantment','Reviewed','Fabric 1.21.1 · soulbound:soulbound'],
 ['soul','Soulbound Enchantment · lullaby','ly-soulbound-enchantment','Reviewed','Fabric 1.21.1 · soulbound_enchantment:soulbound'],
 ['soul','Enchantment Solution','https://www.spigotmc.org/resources/enchantment-solution.59556/','Unsupported','Spigot plugin. BKI cannot read plugin-only enchantments.']
]
for (const [groups,title,slug,status,note] of integrations) {
  const a=document.createElement('a')
  a.className='mod'
  a.href=slug.startsWith('https://')?slug:['baubles','ensorcellation','sfs-soulbound','enderio'].includes(slug)?'https://www.curseforge.com/minecraft/mc-mods/'+slug:'https://modrinth.com/mod/'+slug
  a.dataset.groups=groups
  a.innerHTML='<div><b>'+title+' <svg><use href="#out"/></svg></b><small>'+note+'</small></div><span class="tag '+status.toLowerCase()+'">'+status+'</span>'
  $('mods').append(a)
}
const filters=document.querySelectorAll('[data-group]')
filters.forEach(btn=>btn.onclick=()=>{
  filters.forEach(other=>other.setAttribute('aria-pressed',String(btn===other)))
  const type=btn.dataset.group
  for (const mod of $('mods').children) mod.hidden=type!=='all' && !mod.dataset.groups.split(' ').includes(type)
})

const versions = {
  Fabric:['26.4.1','26.4','26.3','26.2','26.1.2','26.1.1','26.1',...Array.from({length:11},(_,i)=>'1.21.'+(11-i)),'1.20.1','1.19.2','1.15.2'],
  Forge:['1.21.1','1.20.1','1.19.2','1.15.2','1.12.2','1.7.10'],
  NeoForge:['1.21.1','1.20.1']
}
function target(){
  const v=$('game').value
  const java=v.startsWith('26.')?25:v.startsWith('1.21.')?21:['1.19.2','1.20.1'].includes(v)?17:8
  $('runtime').textContent='Java '+java+' · '+$('loader').value+' · Minecraft '+v
  $('jar').href='https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.5/BalancedKeepInventory-'+$('loader').value+'-'+v+'-0.2.5.jar'
}
function populate(){
  const list=versions[$('loader').value], previous=$('game').value
  $('game').replaceChildren(...list.map(v=>new Option(v,v)))
  if(list.includes(previous)) $('game').value=previous
  target()
}
populate()
$('loader').onchange=populate
$('game').onchange=target
document.querySelectorAll('.download').forEach(link=>link.onclick=event=>{
  if(event.metaKey||event.ctrlKey||!$('chooser').showModal)return
  event.preventDefault()
  $('chooser').showModal()
})
$('chooser').onclick=e=>{if(e.target===$('chooser')) {
  const r=e.target.getBoundingClientRect()
  if(e.clientX<r.left||e.clientX>r.right||e.clientY<r.top||e.clientY>r.bottom)e.target.close()
}}
