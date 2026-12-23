const $ = id => document.getElementById(id)
const menu = $('menu')
function toggle(open) {
  $('nav').classList.toggle('open',open)
  menu.setAttribute('aria-expanded',String(open))
}
menu.onclick = () => toggle(menu.getAttribute('aria-expanded') !== 'true')
$('nav').onclick = () => toggle(false)
document.addEventListener('keydown',event => { if (event.key === 'Escape') toggle(false) })

// Vanilla Java Edition item textures. The grass block uses the inventory model.
const gear = ['diamond_pickaxe', 'iron_sword', 'iron_chestplate', 'diamond_boots']
const cargo = [['grass_block', 64], ['apple', 12], ['diamond', 8], ['torch', 32]]
const total = cargo.reduce((sum, [, count]) => sum + count, 0)

// Keep the same image elements as the slider moves. Only stack counts change.
function inventoryRow(id, equipment) {
  const row = $(id)
  const items = [...equipment, ...cargo.map(([item]) => item)]
  const stacks = []
  for (let i = 0; i < 8; i++) {
    const slot = document.createElement('div')
    slot.className = 'slot'
    row.append(slot)
    const item = items[i]
    if (!item) continue

    const name = item.split('_').map(word => word[0].toUpperCase() + word.slice(1)).join(' ')
    const icon = new Image(16, 16)
    icon.src = 'assets/items/' + item + '.png'
    icon.alt = ''
    icon.draggable = false
    const count = document.createElement('i')
    slot.append(icon, count)
    stacks.push(amount => {
      icon.hidden = !amount
      count.textContent = amount > 1 ? amount : ''
      slot.title = amount ? name + ' × ' + amount : ''
      if (amount) {
        slot.setAttribute('role', 'img')
        slot.setAttribute('aria-label', slot.title)
      } else {
        slot.removeAttribute('role')
        slot.removeAttribute('aria-label')
      }
    })
  }
  equipment.forEach((_, i) => stacks[i](1))
  return stacks.slice(equipment.length)
}
const kept = inventoryRow('kept', gear)
const dropped = inventoryRow('dropped', [])
// Slider steps produce whole units for all four example stacks.
function preview(random = false) {
  const percent = Number($('share').value)
  const retained = total * percent / 100
  let needed = retained, remaining = total
  cargo.forEach(([, amount], i) => {
    let n = amount * percent / 100
    if (random) {
      n = 0
      for (let j = 0; j < amount; j++) {
        if (Math.random() * remaining < needed) { n++; needed-- }
        remaining--
      }
    }
    kept[i](n)
    dropped[i](amount - n)
  })
  $('split-demo').hidden = percent === 0 || percent === 100
  $('even').setAttribute('aria-pressed',String(!random))
  $('random').setAttribute('aria-pressed',String(random))
  $('random').textContent = random ? 'Roll again' : 'Try random'
  $('value').textContent = percent+'%'
  $('explain').textContent = 'You keep your gear and '+retained+' of '+total+' other items.'
}
$('share').oninput = () => preview()
$('even').onclick = () => preview()
$('random').onclick = () => preview(true)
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
 ['bags','Shulker boxes','https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#keep-the-backpack-and-risk-the-contents','Tested','All 17 variants · Original slot refill and missing box drops with Corpse on NeoForge 1.21.1'],
 ['bags','Vanilla bundles','https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#keep-the-backpack-and-risk-the-contents','Tested','Split contents and refill from Corpse · NeoForge 1.21.1'],
 ['bags','Sophisticated Backpacks','sophisticated-backpacks','Tested','Main storage and Corpse refill · 3.25.28.1537'],
 ['bags','Traveler’s Backpack','travelersbackpack','Tested','Cargo split and Corpse refill in a regular inventory slot · 10.1.33'],
 ['bags','Useful Backpacks','useful-backpacks','Tested','Cargo split and Corpse refill · 3.0.2.129'],
 ['bags','Inmis','inmis','Adapter','Fabric 1.21.1 storage adapter. Verify recovery in your pack.'],
 ['bags','Beans Backpacks (Legacy)','beans-backpacks','Limited','Whole bags only · Forge 1.20.1. No cargo split or refill.'],
 ['bags','Thermal Expansion','thermal-expansion','Whole item','Satchels across tiers on Forge 1.7.10 and 1.12.2'],
 ['bags','Quark','quark','Whole item','Seed pouch and Quark Oddities backpack'],
 ['bags','Forestry','forestry','Whole item','Profession backpacks and woven tiers'],
 ['bags','Botania','botania','Whole item','Flower pouch, including older flowerBag IDs'],
 ['bags','Create','create','Whole item','All 16 toolbox colors'],
 ['bags','Immersive Engineering','immersiveengineering','Whole item','Toolbox'],
 ['bags','Supplementaries','supplementaries','Whole item','Sack and quiver'],
 ['bags','Occultism','occultism','Whole item','Satchel'],
 ['bags','ProjectE','https://www.curseforge.com/minecraft/mc-mods/projecte','Whole item','Alchemical bags. Shared storage stays under ProjectE control'],
 ['bags','Actually Additions','actually-additions','Whole item','Storage bag. Excludes the void bag'],
 ['bags','Cyclic','cyclic','Whole item','Storage bag and lunchbox'],
 ['bags','Industrial Foregoing','industrial-foregoing','Whole item','Infinity backpack via the standard backpack name rule'],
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
  $('jar').href='https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.10/BalancedKeepInventory-'+$('loader').value+'-'+v+'-0.2.10.jar'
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
