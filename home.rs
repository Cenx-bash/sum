use crate::components::product_card::ProductCard;
use crate::services::api::PRODUCTS;
use leptos::*;
use leptos_router::*;

#[component]
pub fn Home() -> impl IntoView {
    let steps = [
        (
            "01",
            "Collected",
            "Makers gather discarded plastic, wood, fabric and fibre from their communities.",
        ),
        (
            "02",
            "Crafted",
            "Local artisans turn it into durable furniture, decor, bags and fashion.",
        ),
        (
            "03",
            "Delivered",
            "You get a one-of-a-kind piece with its material story.",
        ),
    ];
    view! {
        <div class="hero">
            <div><h1>"Design that"<br/>"doesn’t cost"<br/><em>"the earth."</em></h1>
                <p class="lede">"Furniture, decor and fashion crafted entirely from upcycled materials by local Filipino artisans."</p>
                <div class="hero-ctas"><A href="/browse" class="btn btn-primary">"Shop Now"</A><A href="/seller" class="btn btn-outline">"Meet the Makers"</A></div>
                <p class="proof">"★★★★★ "<b>"4.8"</b>" from 3,800+ orders · "<b>"127"</b>" local makers"</p></div>
            <div class="hero-visual"><img src="https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1000&q=80" alt="Upcycled furniture"/></div>
        </div>
        <section class="section"><div class="section-head"><h2>"Trending now"</h2><A href="/browse">"View all →"</A></div>
            <div class="grid grid-4">{PRODUCTS[..4].iter().map(|p| view!{<ProductCard p/>}).collect_view()}</div></section>
        <section class="section"><div class="section-head"><h2>"How ReBayan works"</h2></div>
            <div class="steps">{steps.iter().map(|(n,t,d)| view!{<div class="step"><span class="step-n">{*n}</span><h3>{*t}</h3><p>{*d}</p></div>}).collect_view()}</div></section>
        <section class="section banner"><h2>"Join the circular economy"</h2>
            <p>"Every purchase supports local artisans and diverts waste from oceans and landfills."</p>
            <A href="/sustainability" class="btn btn-primary">"See our impact"</A></section>
    }
}
